package de.javaee.modulhandbuch.backend.export;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.BeforeEach;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Spec handbuch-export (FA-06): Inhalt des Word-Dokuments, nachgelesen mit Apache POI. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WordExportTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ExportService export;

    long handbuch;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id"))
                .longValue();
    }

    long post(String url, String json) throws Exception {
        return id(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON).content(json)));
    }

    long modul(String titel, int credits) throws Exception {
        return post("/api/module", """
                {"titel":"%s","credits":%d,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel, credits));
    }

    void zuordnen(long modul, int semester) throws Exception {
        post("/api/modulzuordnungen", """
                {"handbuchId":%d,"modulId":%d,"studiensemester":%d,"art":"PFLICHT","position":99}"""
                .formatted(handbuch, modul, semester));
    }

    /** Text des Dokuments in Lesereihenfolge: Absätze einzeln, Tabellenzeilen mit " | " verbunden. */
    static List<String> zeilen(byte[] docx) throws Exception {
        List<String> zeilen = new ArrayList<>();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            for (IBodyElement e : doc.getBodyElements()) {
                if (e instanceof XWPFParagraph p && !p.getText().isBlank()) {
                    zeilen.add(p.getText());
                } else if (e instanceof XWPFTable t) {
                    t.getRows().forEach(r -> zeilen.add(r.getTableCells().stream()
                            .map(c -> c.getText().strip()).collect(Collectors.joining(" | "))));
                }
            }
        }
        return zeilen;
    }

    static int index(List<String> zeilen, String text) {
        for (int i = 0; i < zeilen.size(); i++) {
            if (zeilen.get(i).contains(text)) {
                return i;
            }
        }
        throw new AssertionError("'" + text + "' nicht gefunden in " + zeilen);
    }

    @BeforeEach
    void setUp() throws Exception {
        long sg = post("/api/studiengaenge", """
                {"name":"Informatik","abschluss":"Bachelor of Science","gesamtCredits":180}""");
        handbuch = post("/api/modulhandbuecher", """
                {"studiengangId":%d,"version":"FPO 2026","pruefungsordnung":"FPO März 2026","gueltigAb":"2026-10-01",
                 "anzahlSemester":6}""".formatted(sg));
    }

    @Test
    void titelseiteMitStudiengangVersionPruefungsordnungUndGueltigAb() throws Exception {
        zuordnen(modul("M", 5), 1);
        List<String> z = zeilen(export.exportiere(handbuch));

        assertThat(z.subList(0, 6)).anySatisfy(s -> assertThat(s).contains("Informatik"));
        assertThat(z.subList(0, 6)).anySatisfy(s -> assertThat(s).contains("FPO 2026"));
        assertThat(z.subList(0, 6)).anySatisfy(s -> assertThat(s).contains("FPO März 2026"));
        assertThat(z.subList(0, 6)).anySatisfy(s -> assertThat(s).contains("01.10.2026"));
    }

    @Test
    void reihenfolgeTitelseiteVerlaufsplanModulblaetter() throws Exception {
        zuordnen(modul("Mathematik 1", 5), 1);
        List<String> z = zeilen(export.exportiere(handbuch));

        int titel = index(z, "Modulhandbuch");
        int plan = index(z, "Studienverlaufsplan");
        int blatt = index(z, "Modulblatt: Mathematik 1");
        assertThat(titel).isLessThan(plan);
        assertThat(plan).isLessThan(blatt);
    }

    @Test
    void verlaufsplanMitCreditsUndSummeJeSemester() throws Exception {
        zuordnen(modul("Mathematik 1", 5), 1);
        zuordnen(modul("Programmierung 1", 5), 1);
        zuordnen(modul("Grundlagen", 10), 1);
        zuordnen(modul("Datenbanken", 6), 2);
        List<String> z = zeilen(export.exportiere(handbuch));

        // Semesternummer nur in der ersten Zeile; die Zelle ist über die Gruppe bis zur Summe verbunden
        assertThat(z).containsSubsequence(
                "Semester | Modul | Art | Credits",
                "1 | Mathematik 1 | Pflicht | 5",
                " | Programmierung 1 | Pflicht | 5",
                " | Grundlagen | Pflicht | 10",
                " | Summe Semester 1 |  | 20",
                "2 | Datenbanken | Pflicht | 6",
                " | Summe Semester 2 |  | 6");
    }

    @Test
    void verlaufsplanMitVerbundenerSemesterzelleUndWiederholterKopfzeile() throws Exception {
        zuordnen(modul("Mathematik 1", 5), 1);
        zuordnen(modul("Programmierung 1", 5), 1);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(export.exportiere(handbuch)))) {
            XWPFTable plan = doc.getTables().get(0);
            assertThat(plan.getRow(0).isRepeatHeader()).isTrue();
            assertThat(plan.getRows()).hasSize(4);
            assertThat(plan.getRows().stream().skip(1).map(r -> r.getCell(0).getCTTc().getTcPr().getVMerge().getVal()))
                    .containsExactly(STMerge.RESTART, STMerge.CONTINUE, STMerge.CONTINUE);
        }
    }

    @Test
    void modulblaetterNachSemesterSortiert() throws Exception {
        zuordnen(modul("Drittes", 5), 3);
        zuordnen(modul("Erstes", 5), 1);
        zuordnen(modul("Zweites", 5), 2);
        List<String> z = zeilen(export.exportiere(handbuch));

        assertThat(index(z, "Modulblatt: Erstes")).isLessThan(index(z, "Modulblatt: Zweites"));
        assertThat(index(z, "Modulblatt: Zweites")).isLessThan(index(z, "Modulblatt: Drittes"));
    }

    @Test
    void alleModuleMitIhrenFeldern() throws Exception {
        long beauftragt = post("/api/dozenten", "{\"titel\":\"Prof. Dr.\",\"vorname\":\"Anna\",\"nachname\":\"Müller\"}");
        long lehrend = post("/api/dozenten", "{\"vorname\":\"Bernd\",\"nachname\":\"Schmidt\"}");
        long buch = post("/api/literatur", """
                {"autoren":"Papula, L.","titel":"Mathematik für Ingenieure","jahr":2024,"auflage":"16. Aufl.","verlag":"Springer"}""");
        long voll = post("/api/module", """
                {"kennnummer":"INF-101","titel":"Mathematik für Informatiker 1","credits":5,"workload":125,
                 "kontaktzeit":60,"dauerSemester":1,"haeufigkeit":"JEDES_SEMESTER",
                 "lernergebnisse":"Lernergebnisse-Text","inhalte":"Inhalte-Text","lehrUndLernformen":"Vorlesung und Übung",
                 "formaleVoraussetzungen":"keine","inhaltlicheVoraussetzungen":"Schulmathematik","pruefungsform":"Klausur 90 min",
                 "pruefungsvorleistung":"Übungsschein","vergabeVoraussetzungen":"bestandene Klausur","verwendung":"B.Sc. Informatik",
                 "sonstiges":"Sonstiges-Text",
                 "lehrveranstaltungen":[{"art":"Vorlesung","sws":2,"gruppengroesse":120},{"art":"Übung","sws":1.5,"gruppengroesse":30}],
                 "modulbeauftragterId":%d,"lehrendeIds":[%d,%d],"literaturIds":[%d]}"""
                .formatted(beauftragt, beauftragt, lehrend, buch));
        zuordnen(voll, 1);
        for (int i = 2; i <= 5; i++) {
            zuordnen(modul("Modul " + i, 5), i);
        }
        List<String> z = zeilen(export.exportiere(handbuch));

        for (String titel : List.of("Mathematik für Informatiker 1", "Modul 2", "Modul 3", "Modul 4", "Modul 5")) {
            assertThat(z).contains("Modulblatt: " + titel);
        }
        assertThat(z).contains(
                "Kennnummer | INF-101",
                "Credits | 5",
                "Workload | 125 h",
                "Kontaktzeit | 60 h",
                "Selbststudium | 65 h",
                "Dauer | 1 Semester",
                "Häufigkeit | jedes Semester",
                "Lernergebnisse | Lernergebnisse-Text",
                "Inhalte | Inhalte-Text",
                "Lehr- und Lernformen | Vorlesung und Übung",
                "Formale Voraussetzungen | keine",
                "Inhaltliche Voraussetzungen | Schulmathematik",
                "Prüfungsform | Klausur 90 min",
                "Prüfungsvorleistung | Übungsschein",
                "Voraussetzungen für die Vergabe von Credits | bestandene Klausur",
                "Verwendung | B.Sc. Informatik",
                "Sonstiges | Sonstiges-Text",
                "Modulbeauftragte(r) | Prof. Dr. Anna Müller",
                "Lehrende | Prof. Dr. Anna Müller, Bernd Schmidt");
        assertThat(z).anySatisfy(s -> assertThat(s).startsWith("Lehrveranstaltungen | ")
                .contains("Vorlesung, 2 SWS, Gruppengröße 120").contains("Übung, 1,5 SWS, Gruppengröße 30"));
        assertThat(z).anySatisfy(s -> assertThat(s).startsWith("Literatur | ")
                .contains("Papula, L.: Mathematik für Ingenieure. 16. Aufl., Springer, 2024"));
    }

    @Test
    void zeilenumbruecheImTextWerdenZeilenumbruecheInWord() throws Exception {
        long m = post("/api/module", """
                {"titel":"Mehrzeilig","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,
                 "haeufigkeit":"WINTERSEMESTER","inhalte":"• Erstens\\n• Zweites\\r\\n• Drittes"}""");
        zuordnen(m, 1);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(export.exportiere(handbuch)))) {
            XWPFRun run = doc.getTables().stream()
                    .flatMap(t -> t.getRows().stream())
                    .filter(r -> r.getCell(0).getText().equals("Inhalte"))
                    .findFirst().orElseThrow()
                    .getCell(1).getParagraphs().get(0).getRuns().get(0);

            assertThat(run.getCTR().sizeOfBrArray()).isEqualTo(2);
            assertThat(run.getCTR().getTList()).extracting(t -> t.getStringValue())
                    .containsExactly("• Erstens", "• Zweites", "• Drittes");
            assertThat(run.text()).isEqualTo("• Erstens\n• Zweites\n• Drittes");
        }
    }

    @Test
    void veroeffentlichtesHandbuchExportieren() throws Exception {
        zuordnen(modul("M", 5), 1);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/modulhandbuecher/{id}/veroeffentlichung", handbuch)).andExpect(status().isOk());

        mvc.perform(get("/api/modulhandbuecher/{id}/export", handbuch)).andExpect(status().isOk());
        assertThat(zeilen(export.exportiere(handbuch))).contains("Modulblatt: M");
    }

    @Test
    void echterEndpunktLiefertLesbaresDocxUndPdfIst501() throws Exception {
        zuordnen(modul("M", 5), 1);
        byte[] datei = mvc.perform(get("/api/modulhandbuecher/{id}/export", handbuch))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(zeilen(datei)).contains("Modulblatt: M");

        mvc.perform(get("/api/modulhandbuecher/{id}/export?format=pdf", handbuch)).andExpect(status().isNotImplemented());
        mvc.perform(get("/api/modulhandbuecher/999999/export")).andExpect(status().isNotFound());
    }
}
