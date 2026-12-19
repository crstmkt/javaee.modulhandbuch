package de.javaee.modulhandbuch.backend.zuordnung;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Spec modulzuordnungen (FA-04) und API des Studienplaners (FA-10) über /api/modulzuordnungen. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ModulzuordnungApiTest {

    @Autowired
    MockMvc mvc;

    long handbuch;
    long studiengang;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    ResultActions json(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b, String body) throws Exception {
        return mvc.perform(b.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    long handbuch(String version, int anzahlSemester, int max) throws Exception {
        return id(json(post("/api/modulhandbuecher"), """
                {"studiengangId":%d,"version":"%s","anzahlSemester":%d,"maxModuleProSemester":%d}"""
                .formatted(studiengang, version, anzahlSemester, max)).andExpect(status().isCreated()));
    }

    long modul(String titel, int credits) throws Exception {
        return id(json(post("/api/module"), """
                {"titel":"%s","credits":%d,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel, credits)).andExpect(status().isCreated()));
    }

    ResultActions zuordnen(long hb, long modul, int semester, String art) throws Exception {
        return json(post("/api/modulzuordnungen"), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":%d,"art":"%s"}""".formatted(hb, modul, semester, art));
    }

    @BeforeEach
    void setUp() throws Exception {
        studiengang = id(json(post("/api/studiengaenge"), """
                {"name":"Informatik","abschluss":"B.Sc.","gesamtCredits":180}""").andExpect(status().isCreated()));
        handbuch = handbuch("FPO 2026", 6, 6);
    }

    @Test
    void modulZuordnen() throws Exception {
        long m = modul("Mathematik 1", 5);
        long z = id(zuordnen(handbuch, m, 1, "PFLICHT")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.handbuchId").value(handbuch))
                .andExpect(jsonPath("$.modulId").value(m))
                .andExpect(jsonPath("$.studiensemester").value(1))
                .andExpect(jsonPath("$.art").value("PFLICHT"))
                .andExpect(jsonPath("$.position").value(0)));

        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", handbuch))
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$[0].id").value(z));
        mvc.perform(get("/api/modulzuordnungen/{id}", z)).andExpect(jsonPath("$.modulId").value(m));
    }

    @Test
    void wahlpflichtmodulMitStudienrichtung() throws Exception {
        json(post("/api/modulzuordnungen"), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":5,"art":"WAHLPFLICHT","studienrichtung":"Künstliche Intelligenz"}"""
                .formatted(handbuch, modul("KI", 5)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.art").value("WAHLPFLICHT"))
                .andExpect(jsonPath("$.studienrichtung").value("Künstliche Intelligenz"));
    }

    @Test
    void semesterKleinerAlsEins() throws Exception {
        zuordnen(handbuch, modul("M", 5), 0, "PFLICHT")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.studiensemester").exists());
        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", handbuch)).andExpect(header().string("X-Total-Count", "0"));
    }

    @Test
    void artFehlt() throws Exception {
        json(post("/api/modulzuordnungen"), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":1}""".formatted(handbuch, modul("M", 5)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.art").exists());
    }

    @Test
    void semesterAusserhalbDesHandbuchs() throws Exception {
        zuordnen(handbuch, modul("M", 5), 7, "PFLICHT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").value("Semester 7 liegt außerhalb des Handbuchs (1 bis 6)."));
    }

    @Test
    void modulDoppeltImHandbuch() throws Exception {
        long m = modul("M", 5);
        zuordnen(handbuch, m, 1, "PFLICHT").andExpect(status().isCreated());
        zuordnen(handbuch, m, 2, "PFLICHT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
    }

    @Test
    void dasselbeModulInVerschiedenenHandbuechern() throws Exception {
        long m = modul("M", 5);
        long zweites = handbuch("FPO 2023", 6, 6);
        zuordnen(handbuch, m, 1, "PFLICHT").andExpect(status().isCreated());
        zuordnen(zweites, m, 1, "PFLICHT").andExpect(status().isCreated());
    }

    @Test
    void maximumGiltAuchFuerDieApi() throws Exception {
        long klein = handbuch("Klein", 6, 2);
        zuordnen(klein, modul("A", 5), 3, "PFLICHT").andExpect(status().isCreated());
        zuordnen(klein, modul("B", 5), 3, "PFLICHT").andExpect(status().isCreated());
        zuordnen(klein, modul("C", 5), 3, "PFLICHT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").value("In Semester 3 sind höchstens 2 Module erlaubt."));
    }

    @Test
    void unbekanntesHandbuchOderModul() throws Exception {
        zuordnen(999999, modul("M", 5), 1, "PFLICHT").andExpect(status().isNotFound());
        zuordnen(handbuch, 999999, 1, "PFLICHT").andExpect(status().isNotFound());
        mvc.perform(get("/api/modulzuordnungen/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/modulzuordnungen/999999")).andExpect(status().isNotFound());
    }

    @Test
    void zuordnungAendern() throws Exception {
        long m = modul("M", 5);
        long z = id(zuordnen(handbuch, m, 1, "PFLICHT").andExpect(status().isCreated()));

        json(put("/api/modulzuordnungen/{id}", z), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":3,"art":"WAHLPFLICHT","studienrichtung":"Systemintegration","position":0}"""
                .formatted(handbuch, m))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studiensemester").value(3))
                .andExpect(jsonPath("$.art").value("WAHLPFLICHT"))
                .andExpect(jsonPath("$.studienrichtung").value("Systemintegration"))
                .andExpect(jsonPath("$.handbuchId").value(handbuch))
                .andExpect(jsonPath("$.modulId").value(m));
    }

    @Test
    void handbuchUndModulBleibenFest() throws Exception {
        long m = modul("M", 5);
        long anderes = modul("N", 5);
        long z = id(zuordnen(handbuch, m, 1, "PFLICHT").andExpect(status().isCreated()));

        json(put("/api/modulzuordnungen/{id}", z), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":1,"art":"PFLICHT"}""".formatted(handbuch, anderes))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verschiebenInVollesSemester() throws Exception {
        long klein = handbuch("Klein", 6, 1);
        zuordnen(klein, modul("A", 5), 1, "PFLICHT").andExpect(status().isCreated());
        long b = modul("B", 5);
        long z = id(zuordnen(klein, b, 2, "PFLICHT").andExpect(status().isCreated()));

        json(put("/api/modulzuordnungen/{id}", z), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":1,"art":"PFLICHT"}""".formatted(klein, b))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").value("In Semester 1 sind höchstens 1 Module erlaubt."));
    }

    @Test
    void zuordnungEntfernen() throws Exception {
        long m = modul("M", 5);
        long z = id(zuordnen(handbuch, m, 1, "PFLICHT").andExpect(status().isCreated()));

        mvc.perform(delete("/api/modulzuordnungen/{id}", z))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modulId").value(m));
        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", handbuch)).andExpect(header().string("X-Total-Count", "0"));
        mvc.perform(get("/api/module/{id}", m)).andExpect(status().isOk());
    }

    @Test
    void nurModuleDieNochNichtImHandbuchSind() throws Exception {
        long a = modul("Mathematik 1", 5);
        modul("Mathematik 2", 5);
        modul("Programmierung", 5);
        zuordnen(handbuch, a, 1, "PFLICHT").andExpect(status().isCreated());

        mvc.perform(get("/api/module?nichtInHandbuch={hb}&sort=titel,asc", handbuch))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].titel", contains("Mathematik 2", "Programmierung")));
        mvc.perform(get("/api/module?nichtInHandbuch={hb}&q=mathe", handbuch))
                .andExpect(jsonPath("$[*].titel", contains("Mathematik 2")));
    }
}
