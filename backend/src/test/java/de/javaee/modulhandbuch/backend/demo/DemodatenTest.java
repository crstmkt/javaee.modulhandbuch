package de.javaee.modulhandbuch.backend.demo;

import static org.assertj.core.api.Assertions.assertThat;

import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.export.ExportService;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchDto;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchService;
import de.javaee.modulhandbuch.backend.zuordnung.StudienplanerService;
import de.javaee.modulhandbuch.backend.zuordnung.StudienverlaufsplanDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Demodaten (10.4) in eigener H2-Datenbank: echtes Modulhandbuch Angewandte Informatik, Planer und Export gefüllt. */
@SpringBootTest(properties = {
        "modulhandbuch.demodaten=true",
        "spring.datasource.url=jdbc:h2:mem:demodaten;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1"})
class DemodatenTest {

    @Autowired ModulhandbuchService handbuecher;
    @Autowired StudienplanerService planer;
    @Autowired ExportService export;

    @Test
    void echterDatensatzAngewandteInformatik() {
        ModulhandbuchDto hb = handbuch("WS 2026/27");
        assertThat(hb.anzahlSemester()).isEqualTo(9);

        StudienverlaufsplanDto plan = planer.verlaufsplan(hb.id());
        assertThat(plan.semester()).hasSize(9);
        assertThat(plan.semester().stream().mapToInt(s -> s.module().size()).sum()).isEqualTo(42);
        assertThat(plan.semester().getFirst().module()).extracting(StudienverlaufsplanDto.Eintrag::titel)
                .containsExactly("Mathematik für Informatiker 1",
                        "Studiertechniken und wissenschaftliches Arbeiten (Studier- und Präsentationstechniken)",
                        "Grundlagen der Programmierung");
        assertThat(plan.semester().getFirst().creditsSumme()).isEqualTo(20);
        assertThat(plan.semester().get(3).module()).anySatisfy(m -> {
            assertThat(m.titel()).isEqualTo("Datenbanken 2");
            assertThat(m.studienrichtung()).isEqualTo("Anwendungsentwicklung, Künstliche Intelligenz");
        });
        assertThat(plan.semester().get(6).module()).anySatisfy(m -> {
            assertThat(m.titel()).isEqualTo("Java Enterprise Edition");
            assertThat(m.studienrichtung()).isEqualTo("Anwendungsentwicklung");
        });

        assertThat(export.exportiere(hb.id())).hasSizeGreaterThan(20_000);
    }

    private ModulhandbuchDto handbuch(String version) {
        return handbuecher.liste(new Listenabfrage(null, null, null, null), null, null).getContent().stream()
                .filter(h -> h.version().equals(version)).findFirst().orElseThrow();
    }
}
