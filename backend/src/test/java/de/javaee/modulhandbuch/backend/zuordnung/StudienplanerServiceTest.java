package de.javaee.modulhandbuch.backend.zuordnung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchEingabe;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchRepository;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchService;
import de.javaee.modulhandbuch.backend.handbuch.Status;
import de.javaee.modulhandbuch.backend.modul.Haeufigkeit;
import de.javaee.modulhandbuch.backend.modul.ModulEingabe;
import de.javaee.modulhandbuch.backend.modul.ModulService;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangEingabe;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Zusammenspiel der Platzierungsregeln im StudienplanerService (Facade). */
@SpringBootTest
@Transactional
class StudienplanerServiceTest {

    @Autowired StudienplanerService planer;
    @Autowired ModulzuordnungRepository zuordnungen;
    @Autowired StudiengangService studiengaenge;
    @Autowired ModulhandbuchService handbuecher;
    @Autowired ModulhandbuchRepository handbuchRepository;
    @Autowired ModulService module;

    long handbuch;
    int zaehler;

    @BeforeEach
    void setUp() {
        long sg = studiengaenge.lege(new StudiengangEingabe("Informatik", "B.Sc.", 180)).id();
        handbuch = handbuecher.lege(new ModulhandbuchEingabe(sg, "FPO 2026", null, null, 6, 2)).id();
    }

    long modul() {
        zaehler++;
        return module.lege(new ModulEingabe(null, "Modul " + zaehler, 5, 125, 18, 1, Haeufigkeit.WINTERSEMESTER,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null)).id();
    }

    ModulzuordnungDto platziere(long modul, int semester, int position) {
        return planer.platziere(new ModulzuordnungEingabe(handbuch, modul, semester, Art.PFLICHT, null, position));
    }

    List<String> semester(int s) {
        return planer.liste(handbuch).stream()
                .filter(z -> z.studiensemester() == s)
                .map(z -> z.modulId() + "@" + z.position())
                .toList();
    }

    @Test
    void platzierenSpeichertDieZuordnung() {
        long m = modul();
        ModulzuordnungDto z = planer.platziere(
                new ModulzuordnungEingabe(handbuch, m, 1, Art.WAHLPFLICHT, "Künstliche Intelligenz", 0));

        assertThat(z.id()).isNotNull();
        assertThat(zuordnungen.findById(z.id())).hasValueSatisfying(gespeichert -> {
            assertThat(gespeichert.getStudiensemester()).isEqualTo(1);
            assertThat(gespeichert.getArt()).isEqualTo(Art.WAHLPFLICHT);
            assertThat(gespeichert.getStudienrichtung()).isEqualTo("Künstliche Intelligenz");
        });
    }

    @Test
    void jedeRegelWirdGeprueftUndNichtsGespeichert() {
        long a = modul();
        long b = modul();
        long c = modul();
        platziere(a, 1, 0);
        platziere(b, 1, 1);

        assertThatThrownBy(() -> platziere(c, 7, 0)).isInstanceOf(KonfliktException.class).hasMessageContaining("Semester 7");
        assertThatThrownBy(() -> platziere(a, 2, 0)).isInstanceOf(KonfliktException.class).hasMessageContaining("bereits");
        assertThatThrownBy(() -> platziere(c, 1, 0))
                .isInstanceOf(KonfliktException.class)
                .hasMessage("In Semester 1 sind höchstens 2 Module erlaubt.");
        assertThat(zuordnungen.count()).isEqualTo(2);
    }

    @Test
    void positionOrdnetDieKartenUndNummeriertNeu() {
        long a = modul();
        long b = modul();
        long c = modul();
        handbuecher.finde(handbuch).setMaxModuleProSemester(6);
        platziere(a, 1, 0);
        platziere(b, 1, 1);
        platziere(c, 1, 0); // vorne einfügen

        assertThat(semester(1)).containsExactly(c + "@0", a + "@1", b + "@2");
    }

    @Test
    void verschiebenZwischenSemesternUndInnerhalb() {
        long a = modul();
        long b = modul();
        ModulzuordnungDto za = platziere(a, 1, 0);
        platziere(b, 1, 1);

        planer.verschiebe(za.id(), new ModulzuordnungEingabe(handbuch, a, 2, Art.PFLICHT, null, 0));
        assertThat(semester(1)).containsExactly(b + "@0");
        assertThat(semester(2)).containsExactly(a + "@0");

        // Umsortieren in einem vollen Semester ist erlaubt
        ModulzuordnungDto zb = planer.verschiebe(zuordnungId(b), new ModulzuordnungEingabe(handbuch, b, 2, Art.PFLICHT, null, 0));
        planer.verschiebe(zb.id(), new ModulzuordnungEingabe(handbuch, b, 2, Art.PFLICHT, null, 1));
        assertThat(semester(2)).containsExactly(a + "@0", b + "@1");
    }

    @Test
    void verschiebenInVollesSemesterWirdAbgelehnt() {
        long a = modul();
        long b = modul();
        long c = modul();
        platziere(a, 1, 0);
        platziere(b, 1, 1);
        ModulzuordnungDto zc = platziere(c, 2, 0);

        assertThatThrownBy(() -> planer.verschiebe(zc.id(), new ModulzuordnungEingabe(handbuch, c, 1, Art.PFLICHT, null, 0)))
                .isInstanceOf(KonfliktException.class);
        assertThat(zuordnungen.findById(zc.id())).hasValueSatisfying(z -> assertThat(z.getStudiensemester()).isEqualTo(2));
    }

    @Test
    void artUndStudienrichtungAendern() {
        long a = modul();
        ModulzuordnungDto z = platziere(a, 1, 0);

        ModulzuordnungDto geaendert = planer.verschiebe(z.id(),
                new ModulzuordnungEingabe(handbuch, a, 1, Art.WAHLPFLICHT, "Systemintegration", 0));
        assertThat(geaendert.art()).isEqualTo(Art.WAHLPFLICHT);
        assertThat(geaendert.studienrichtung()).isEqualTo("Systemintegration");
        assertThat(geaendert.handbuchId()).isEqualTo(handbuch);
        assertThat(geaendert.modulId()).isEqualTo(a);
    }

    @Test
    void entfernenNummeriertDieRestlichenKartenNeu() {
        long a = modul();
        long b = modul();
        ModulzuordnungDto za = platziere(a, 1, 0);
        platziere(b, 1, 1);

        planer.entferne(za.id());
        assertThat(semester(1)).containsExactly(b + "@0");
        assertThat(module.lade(a)).isNotNull();
    }

    @Test
    void veroeffentlichtesHandbuchWirdNichtGeaendert() {
        long a = modul();
        long b = modul();
        ModulzuordnungDto za = platziere(a, 1, 0);
        handbuchRepository.findById(handbuch).orElseThrow().setStatus(Status.VEROEFFENTLICHT);

        assertThatThrownBy(() -> platziere(b, 1, 0)).isInstanceOf(KonfliktException.class).hasMessageContaining("veröffentlicht");
        assertThatThrownBy(() -> planer.verschiebe(za.id(), new ModulzuordnungEingabe(handbuch, a, 2, Art.PFLICHT, null, 0)))
                .isInstanceOf(KonfliktException.class);
        assertThatThrownBy(() -> planer.entferne(za.id())).isInstanceOf(KonfliktException.class);
        assertThat(zuordnungen.count()).isEqualTo(1);
    }

    long zuordnungId(long modul) {
        return planer.liste(handbuch).stream().filter(z -> z.modulId() == modul).findFirst().orElseThrow().id();
    }
}
