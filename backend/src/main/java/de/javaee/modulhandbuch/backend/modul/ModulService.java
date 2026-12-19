package de.javaee.modulhandbuch.backend.modul;

import de.javaee.modulhandbuch.backend.api.Filter;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.zuordnung.Modulzuordnung;
import de.javaee.modulhandbuch.backend.zuordnung.ModulzuordnungRepository;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ModulService {

    static final Set<String> SORTIERBAR = Set.of(
            "id", "kennnummer", "titel", "credits", "workload", "kontaktzeit", "dauerSemester", "haeufigkeit");

    private final ModulRepository repository;
    private final ModulMapper mapper;
    private final ModulzuordnungRepository zuordnungen;

    ModulService(ModulRepository repository, ModulMapper mapper, ModulzuordnungRepository zuordnungen) {
        this.repository = repository;
        this.mapper = mapper;
        this.zuordnungen = zuordnungen;
    }

    @Transactional(readOnly = true)
    public Page<ModulDto> liste(Listenabfrage abfrage, String q, Long nichtInHandbuch) {
        Specification<Modul> filter = Specification.allOf(
                Filter.ids(abfrage.ids()), Filter.text(q, "titel", "kennnummer"), nichtIn(nichtInHandbuch));
        return repository.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    /** Nur Module, die dem Handbuch noch nicht zugeordnet sind (Liste rechts im Studienplaner, FA-10). */
    private static Specification<Modul> nichtIn(Long handbuchId) {
        if (handbuchId == null) {
            return Filter.alle();
        }
        return (root, query, cb) -> {
            Subquery<Long> zugeordnet = query.subquery(Long.class);
            Root<Modulzuordnung> z = zugeordnet.from(Modulzuordnung.class);
            zugeordnet.select(z.get("modul").get("id"))
                    .where(cb.equal(z.get("handbuch").get("id"), handbuchId));
            return cb.not(root.get("id").in(zugeordnet));
        };
    }

    @Transactional(readOnly = true)
    public ModulDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    public ModulDto lege(ModulEingabe eingabe) {
        pruefeEindeutig(eingabe, null);
        Modul m = new Modul();
        mapper.uebernehme(eingabe, m);
        return mapper.toDto(repository.save(m));
    }

    public ModulDto aendere(Long id, ModulEingabe eingabe) {
        Modul m = finde(id);
        pruefeEindeutig(eingabe, id);
        mapper.uebernehme(eingabe, m);
        repository.flush();
        return mapper.toDto(m);
    }

    public ModulDto loesche(Long id) {
        Modul m = finde(id);
        if (zuordnungen.existsByModulId(id)) {
            throw new KonfliktException("Das Modul ist einem Modulhandbuch zugeordnet und kann nicht gelöscht werden.");
        }
        ModulDto geloescht = mapper.toDto(m);
        repository.delete(m);
        return geloescht;
    }

    public Modul finde(Long id) {
        return repository.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Modul", id));
    }

    private void pruefeEindeutig(ModulEingabe e, Long eigeneId) {
        String titel = e.titel().trim();
        boolean titelVergeben = eigeneId == null
                ? repository.existsByTitel(titel)
                : repository.existsByTitelAndIdNot(titel, eigeneId);
        if (titelVergeben) {
            throw new KonfliktException("Ein Modul mit dem Titel '" + titel + "' existiert bereits.");
        }
        String kennnummer = ModulMapper.normalisiereKennnummer(e.kennnummer());
        if (kennnummer != null) {
            boolean vergeben = eigeneId == null
                    ? repository.existsByKennnummer(kennnummer)
                    : repository.existsByKennnummerAndIdNot(kennnummer, eigeneId);
            if (vergeben) {
                throw new KonfliktException("Ein Modul mit der Kennnummer '" + kennnummer + "' existiert bereits.");
            }
        }
    }
}
