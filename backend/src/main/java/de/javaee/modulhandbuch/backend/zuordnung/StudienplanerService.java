package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.api.Filter;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.fehler.UngueltigeEingabeException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchRepository;
import de.javaee.modulhandbuch.backend.modul.Modul;
import de.javaee.modulhandbuch.backend.modul.ModulRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Facade für den Studienplaner (FA-04, FA-10): Zuordnungen anlegen, verschieben und entfernen.
 * Prüft alle {@link Platzierungsregel}n und die Sperre veröffentlichter Handbücher; Regeln und
 * Repositories bleiben dahinter verborgen.
 */
@Service
@Transactional
public class StudienplanerService {

    static final Set<String> SORTIERBAR = Set.of("id", "studiensemester", "position", "art", "studienrichtung");

    private final ModulzuordnungRepository zuordnungen;
    private final ModulhandbuchRepository handbuecher;
    private final ModulRepository module;
    private final List<Platzierungsregel> regeln;
    private final ModulzuordnungMapper mapper;

    StudienplanerService(ModulzuordnungRepository zuordnungen, ModulhandbuchRepository handbuecher,
                         ModulRepository module, List<Platzierungsregel> regeln, ModulzuordnungMapper mapper) {
        this.zuordnungen = zuordnungen;
        this.handbuecher = handbuecher;
        this.module = module;
        this.regeln = regeln;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ModulzuordnungDto> liste(Listenabfrage abfrage, Long handbuchId) {
        Specification<Modulzuordnung> filter = Specification.allOf(
                Filter.ids(abfrage.ids()),
                handbuchId == null ? Filter.alle() : (root, q, cb) -> cb.equal(root.get("handbuch").get("id"), handbuchId));
        return zuordnungen.findAll(filter, abfrage.pageable(SORTIERBAR)).map(mapper::toDto);
    }

    /** Alle Zuordnungen eines Handbuchs, nach Semester und Position sortiert. */
    @Transactional(readOnly = true)
    public List<ModulzuordnungDto> liste(Long handbuchId) {
        return zuordnungen.findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc(handbuchId).stream()
                .map(mapper::toDto).toList();
    }

    /**
     * Studienverlaufsplan: alle Semester 1 bis anzahlSemester mit ihren Modulen, der Credit-Summe und dem
     * Notengewicht je Modul (credits / gesamtCredits). Allein aus den Zuordnungen abgeleitet (A-03, NFA-02).
     */
    @Transactional(readOnly = true)
    public StudienverlaufsplanDto verlaufsplan(Long handbuchId) {
        Modulhandbuch handbuch = handbuecher.findById(handbuchId)
                .orElseThrow(() -> NichtGefundenException.fuer("Modulhandbuch", handbuchId));
        int gesamtCredits = handbuch.getStudiengang().getGesamtCredits();
        Map<Integer, List<StudienverlaufsplanDto.Eintrag>> jeSemester = new TreeMap<>();
        for (int s = 1; s <= handbuch.getAnzahlSemester(); s++) {
            jeSemester.put(s, new ArrayList<>());
        }
        for (Modulzuordnung z : zuordnungen.findByHandbuchIdOrderByStudiensemesterAscPositionAscIdAsc(handbuchId)) {
            Modul m = z.getModul();
            jeSemester.computeIfAbsent(z.getStudiensemester(), s -> new ArrayList<>()).add(new StudienverlaufsplanDto.Eintrag(
                    z.getId(), m.getId(), m.getTitel(), m.getCredits(), z.getArt(), z.getStudienrichtung(),
                    (double) m.getCredits() / gesamtCredits));
        }
        List<StudienverlaufsplanDto.Semester> semester = jeSemester.entrySet().stream()
                .map(e -> new StudienverlaufsplanDto.Semester(e.getKey(),
                        e.getValue().stream().mapToInt(StudienverlaufsplanDto.Eintrag::credits).sum(), e.getValue()))
                .toList();
        return new StudienverlaufsplanDto(handbuchId, semester);
    }

    @Transactional(readOnly = true)
    public ModulzuordnungDto lade(Long id) {
        return mapper.toDto(finde(id));
    }

    /** Modul in ein Semester ziehen: neue Zuordnung an der angegebenen Position. */
    public ModulzuordnungDto platziere(ModulzuordnungEingabe e) {
        Modulhandbuch handbuch = handbuecher.findById(e.handbuchId())
                .orElseThrow(() -> NichtGefundenException.fuer("Modulhandbuch", e.handbuchId()));
        pruefeEntwurf(handbuch);
        Modul modul = module.findById(e.modulId()).orElseThrow(() -> NichtGefundenException.fuer("Modul", e.modulId()));
        pruefeRegeln(handbuch, new Platzierung(null, modul.getId(), e.studiensemester()));

        Modulzuordnung z = new Modulzuordnung(handbuch, modul);
        uebernehme(e, z);
        zuordnungen.save(z);
        einreihen(z, position(e));
        return mapper.toDto(z);
    }

    /** Zuordnung verschieben oder Art und Studienrichtung ändern. Handbuch und Modul bleiben fest. */
    public ModulzuordnungDto verschiebe(Long id, ModulzuordnungEingabe e) {
        Modulzuordnung z = finde(id);
        if (!z.getHandbuch().getId().equals(e.handbuchId()) || !z.getModul().getId().equals(e.modulId())) {
            throw new UngueltigeEingabeException("Handbuch und Modul einer Zuordnung können nicht geändert werden.");
        }
        pruefeEntwurf(z.getHandbuch());
        pruefeRegeln(z.getHandbuch(), new Platzierung(id, e.modulId(), e.studiensemester()));

        int altesSemester = z.getStudiensemester();
        uebernehme(e, z);
        einreihen(z, position(e));
        if (altesSemester != z.getStudiensemester()) {
            nummeriere(z.getHandbuch().getId(), altesSemester, null);
        }
        return mapper.toDto(z);
    }

    /** Zuordnung entfernen (Modul zurück in die Liste ziehen); das Modul bleibt erhalten. */
    public ModulzuordnungDto entferne(Long id) {
        Modulzuordnung z = finde(id);
        pruefeEntwurf(z.getHandbuch());
        ModulzuordnungDto entfernt = mapper.toDto(z);
        zuordnungen.delete(z);
        zuordnungen.flush();
        nummeriere(z.getHandbuch().getId(), z.getStudiensemester(), null);
        return entfernt;
    }

    Modulzuordnung finde(Long id) {
        return zuordnungen.findById(id).orElseThrow(() -> NichtGefundenException.fuer("Modulzuordnung", id));
    }

    private void pruefeEntwurf(Modulhandbuch handbuch) {
        if (handbuch.istVeroeffentlicht()) {
            throw new KonfliktException("Das Modulhandbuch ist veröffentlicht und kann nicht mehr geändert werden.");
        }
    }

    private void pruefeRegeln(Modulhandbuch handbuch, Platzierung platzierung) {
        regeln.forEach(regel -> regel.pruefe(handbuch, platzierung));
    }

    private static void uebernehme(ModulzuordnungEingabe e, Modulzuordnung z) {
        z.setStudiensemester(e.studiensemester());
        z.setArt(e.art());
        z.setStudienrichtung(e.studienrichtung() == null || e.studienrichtung().isBlank() ? null : e.studienrichtung().trim());
    }

    private static int position(ModulzuordnungEingabe e) {
        return e.position() == null ? 0 : e.position();
    }

    /** Fügt die Zuordnung an der Position in ihr Semester ein und nummeriert das Semester fortlaufend ab 0. */
    private void einreihen(Modulzuordnung z, int position) {
        nummeriere(z.getHandbuch().getId(), z.getStudiensemester(), new Einfuegen(z, position));
    }

    private record Einfuegen(Modulzuordnung zuordnung, int position) {
    }

    private void nummeriere(Long handbuchId, int semester, Einfuegen einfuegen) {
        List<Modulzuordnung> reihe = new ArrayList<>(
                zuordnungen.findByHandbuchIdAndStudiensemesterOrderByPositionAscIdAsc(handbuchId, semester));
        if (einfuegen != null) {
            reihe.removeIf(x -> x == einfuegen.zuordnung());
            reihe.add(Math.min(einfuegen.position(), reihe.size()), einfuegen.zuordnung());
        }
        for (int i = 0; i < reihe.size(); i++) {
            reihe.get(i).setPosition(i);
        }
    }
}
