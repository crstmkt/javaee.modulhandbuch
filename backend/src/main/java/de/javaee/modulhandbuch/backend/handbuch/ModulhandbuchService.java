package de.javaee.modulhandbuch.backend.handbuch;

import de.javaee.modulhandbuch.backend.api.Filter;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.zuordnung.ModulzuordnungRepository;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ModulhandbuchService {

    static final Set<String> SORTIERBAR = Set.of(
            "id", "version", "pruefungsordnung", "gueltigAb", "status", "anzahlSemester", "maxModuleProSemester");

    private final ModulhandbuchRepository repository;
    private final ModulhandbuchMapper mapper;
    private final ModulzuordnungRepository zuordnungen;

    ModulhandbuchService(ModulhandbuchRepository repository, ModulhandbuchMapper mapper,
                         ModulzuordnungRepository zuordnungen) {
        this.repository = repository;
        this.mapper = mapper;
        this.zuordnungen = zuordnungen;
    }

    @Transactional(readOnly = true)
    public Page<ModulhandbuchDto> liste(Listenabfrage abfrage, Long studiengangId, Status status) {
        Specification<Modulhandbuch> filter = Specification.allOf(
                Filter.ids(abfrage.ids()),
                studiengangId == null ? Filter.alle() : (root, q, cb) -> cb.equal(root.get("studiengang").get("id"), studiengangId),
                Filter.gleich("status", status));
        return repository.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public ModulhandbuchDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    public ModulhandbuchDto lege(ModulhandbuchEingabe eingabe) {
        pruefeVersionEindeutig(eingabe.studiengangId(), eingabe.version().trim(), null);
        Modulhandbuch h = new Modulhandbuch();
        mapper.uebernehme(eingabe, h);
        return mapper.toDto(repository.save(h));
    }

    public ModulhandbuchDto aendere(Long id, ModulhandbuchEingabe eingabe) {
        Modulhandbuch h = finde(id);
        pruefeEntwurf(h);
        pruefeVersionEindeutig(eingabe.studiengangId(), eingabe.version().trim(), id);
        pruefeBelegung(id, eingabe.anzahlSemester(),
                eingabe.maxModuleProSemester() == null ? h.getMaxModuleProSemester() : eingabe.maxModuleProSemester());
        mapper.uebernehme(eingabe, h);
        return mapper.toDto(h);
    }

    public ModulhandbuchDto loesche(Long id) {
        Modulhandbuch h = finde(id);
        pruefeEntwurf(h);
        ModulhandbuchDto geloescht = mapper.toDto(h);
        zuordnungen.deleteAll(zuordnungen.findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc(id));
        repository.delete(h);
        return geloescht;
    }

    /** Tiefe Kopie (Prototype): neues Handbuch im Entwurf mit neuen Zuordnungen auf dieselben Module. */
    public ModulhandbuchDto kopiere(Long id, String neueVersion) {
        Modulhandbuch original = finde(id);
        String version = neueVersion.trim();
        pruefeVersionEindeutig(original.getStudiengang().getId(), version, null);
        Modulhandbuch kopie = repository.save(original.kopie(version));
        zuordnungen.saveAll(zuordnungen.findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc(id).stream()
                .map(z -> z.kopieFuer(kopie))
                .toList());
        return mapper.toDto(kopie);
    }

    /** Status auf VEROEFFENTLICHT setzen; nicht rückgängig zu machen. */
    public ModulhandbuchDto veroeffentliche(Long id) {
        Modulhandbuch h = finde(id);
        if (h.istVeroeffentlicht()) {
            throw new KonfliktException("Das Modulhandbuch ist bereits veröffentlicht.");
        }
        if (!zuordnungen.existsByHandbuchId(id)) {
            throw new KonfliktException("Ein Modulhandbuch ohne Modulzuordnung kann nicht veröffentlicht werden.");
        }
        h.setStatus(Status.VEROEFFENTLICHT);
        return mapper.toDto(h);
    }

    private static void pruefeEntwurf(Modulhandbuch h) {
        if (h.istVeroeffentlicht()) {
            throw new KonfliktException("Das Modulhandbuch ist veröffentlicht und kann nicht mehr geändert oder gelöscht werden.");
        }
    }

    public Modulhandbuch finde(Long id) {
        return repository.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Modulhandbuch", id));
    }

    /** Semesterzahl und Maximum dürfen nicht unter die vorhandene Belegung sinken (FA-10). */
    private void pruefeBelegung(Long handbuchId, int anzahlSemester, int maxModuleProSemester) {
        int hoechstes = zuordnungen.hoechstesBelegtesSemester(handbuchId).orElse(0);
        if (anzahlSemester < hoechstes) {
            throw new KonfliktException("Semester " + hoechstes + " ist belegt; die Anzahl der Semester kann nicht auf "
                    + anzahlSemester + " gesenkt werden.");
        }
        long groessteBelegung = zuordnungen.belegungJeSemesterAbsteigend(handbuchId).stream().findFirst().orElse(0L);
        if (maxModuleProSemester < groessteBelegung) {
            throw new KonfliktException("Ein Semester enthält bereits " + groessteBelegung
                    + " Module; das Maximum kann nicht auf " + maxModuleProSemester + " gesenkt werden.");
        }
    }

    void pruefeVersionEindeutig(Long studiengangId, String version, Long eigeneId) {
        boolean vergeben = eigeneId == null
                ? repository.existsByStudiengangIdAndVersion(studiengangId, version)
                : repository.existsByStudiengangIdAndVersionAndIdNot(studiengangId, version, eigeneId);
        if (vergeben) {
            throw new KonfliktException("Im Studiengang gibt es bereits ein Modulhandbuch mit der Version '" + version + "'.");
        }
    }
}
