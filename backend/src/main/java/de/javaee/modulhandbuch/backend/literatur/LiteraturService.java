package de.javaee.modulhandbuch.backend.literatur;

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
public class LiteraturService {

    static final Set<String> SORTIERBAR = Set.of("id", "autoren", "titel", "jahr", "auflage", "verlag");

    private final LiteraturRepository repository;
    private final LiteraturMapper mapper;
    private final ModulRepository module;

    LiteraturService(LiteraturRepository repository, LiteraturMapper mapper, ModulRepository module) {
        this.repository = repository;
        this.mapper = mapper;
        this.module = module;
    }

    @Transactional(readOnly = true)
    public Page<LiteraturDto> liste(Listenabfrage abfrage, String q) {
        Specification<Literatur> filter = Specification.allOf(
                Filter.ids(abfrage.ids()), Filter.text(q, "autoren", "titel", "verlag"));
        return repository.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public LiteraturDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    public LiteraturDto lege(LiteraturEingabe eingabe) {
        Literatur e = new Literatur();
        mapper.uebernehme(eingabe, e);
        return mapper.toDto(repository.save(e));
    }

    public LiteraturDto aendere(Long id, LiteraturEingabe eingabe) {
        Literatur e = finde(id);
        mapper.uebernehme(eingabe, e);
        return mapper.toDto(e);
    }

    public LiteraturDto loesche(Long id) {
        Literatur e = finde(id);
        if (module.existsByLiteraturId(id)) {
            throw new KonfliktException("Die Literatur wird in mindestens einem Modul verwendet und kann nicht gelöscht werden.");
        }
        LiteraturDto geloescht = mapper.toDto(e);
        repository.delete(e);
        return geloescht;
    }

    public Literatur finde(Long id) {
        return repository.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Literatur", id));
    }
}
