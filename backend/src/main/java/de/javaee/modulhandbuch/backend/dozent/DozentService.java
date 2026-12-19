package de.javaee.modulhandbuch.backend.dozent;

import de.javaee.modulhandbuch.backend.api.Filter;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.modul.ModulRepository;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DozentService {

    static final Set<String> SORTIERBAR = Set.of("id", "titel", "vorname", "nachname");

    private final DozentRepository repository;
    private final DozentMapper mapper;
    private final ModulRepository module;

    DozentService(DozentRepository repository, DozentMapper mapper, ModulRepository module) {
        this.repository = repository;
        this.mapper = mapper;
        this.module = module;
    }

    @Transactional(readOnly = true)
    public Page<DozentDto> liste(Listenabfrage abfrage, String q) {
        Specification<Dozent> filter = Specification.allOf(
                Filter.ids(abfrage.ids()), Filter.text(q, "titel", "vorname", "nachname"));
        return repository.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public DozentDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    public DozentDto lege(DozentEingabe eingabe) {
        Dozent e = new Dozent();
        mapper.uebernehme(eingabe, e);
        return mapper.toDto(repository.save(e));
    }

    public DozentDto aendere(Long id, DozentEingabe eingabe) {
        Dozent e = finde(id);
        mapper.uebernehme(eingabe, e);
        return mapper.toDto(e);
    }

    public DozentDto loesche(Long id) {
        Dozent e = finde(id);
        if (module.existsByModulbeauftragterId(id) || module.existsByLehrendeId(id)) {
            throw new KonfliktException("Der Dozent wird in mindestens einem Modul als Modulbeauftragter oder Lehrender verwendet und kann nicht gelöscht werden.");
        }
        DozentDto geloescht = mapper.toDto(e);
        repository.delete(e);
        return geloescht;
    }

    public Dozent finde(Long id) {
        return repository.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Dozent", id));
    }
}
