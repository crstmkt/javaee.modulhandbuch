package de.javaee.modulhandbuch.backend.studiengang;

import de.javaee.modulhandbuch.backend.api.Filter;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchRepository;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudiengangService {

    static final Set<String> SORTIERBAR = Set.of("id", "name", "abschluss", "gesamtCredits");

    private final StudiengangRepository repository;
    private final StudiengangMapper mapper;
    private final ModulhandbuchRepository handbuecher;

    StudiengangService(StudiengangRepository repository, StudiengangMapper mapper, ModulhandbuchRepository handbuecher) {
        this.repository = repository;
        this.mapper = mapper;
        this.handbuecher = handbuecher;
    }

    @Transactional(readOnly = true)
    public Page<StudiengangDto> liste(Listenabfrage abfrage, String q) {
        Specification<Studiengang> filter = Specification.allOf(
                Filter.ids(abfrage.ids()), Filter.text(q, "name", "abschluss"));
        return repository.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public StudiengangDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    public StudiengangDto lege(StudiengangEingabe eingabe) {
        return mapper.toDto(repository.save(mapper.toEntity(eingabe)));
    }

    public StudiengangDto aendere(Long id, StudiengangEingabe eingabe) {
        Studiengang s = finde(id);
        mapper.uebernehme(eingabe, s);
        return mapper.toDto(s);
    }

    public StudiengangDto loesche(Long id) {
        Studiengang s = finde(id);
        if (handbuecher.existsByStudiengangId(id)) {
            throw new KonfliktException("Der Studiengang hat Modulhandbücher und kann nicht gelöscht werden.");
        }
        StudiengangDto geloescht = mapper.toDto(s);
        repository.delete(s);
        return geloescht;
    }

    Studiengang finde(Long id) {
        return repository.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Studiengang", id));
    }
}
