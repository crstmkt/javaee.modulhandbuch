package de.javaee.modulhandbuch.backend.handbuch;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Spec modulhandbuecher (FA-02, ohne Kopieren und Veröffentlichen) und Standardwert aus Spec studienplaner. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ModulhandbuchApiTest {

    @Autowired
    MockMvc mvc;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    long studiengang(String name) throws Exception {
        return id(mvc.perform(post("/api/studiengaenge").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\",\"abschluss\":\"B.Sc.\",\"gesamtCredits\":180}".formatted(name)))
                .andExpect(status().isCreated()));
    }

    ResultActions anlegen(long studiengangId, String version) throws Exception {
        return mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON).content("""
                {"studiengangId":%d,"version":"%s","pruefungsordnung":"FPO März 2026","gueltigAb":"2026-10-01",
                 "anzahlSemester":7,"maxModuleProSemester":6}""".formatted(studiengangId, version)));
    }

    @Test
    void mehrereHandbuecherJeStudiengang() throws Exception {
        long sg = studiengang("Informatik");
        long a = id(anlegen(sg, "FPO 2023").andExpect(status().isCreated()));
        long b = id(anlegen(sg, "FPO 2026").andExpect(status().isCreated()));

        mvc.perform(get("/api/modulhandbuecher/{id}", a))
                .andExpect(jsonPath("$.studiengangId").value(sg))
                .andExpect(jsonPath("$.version").value("FPO 2023"))
                .andExpect(jsonPath("$.pruefungsordnung").value("FPO März 2026"))
                .andExpect(jsonPath("$.gueltigAb").value("2026-10-01"))
                .andExpect(jsonPath("$.anzahlSemester").value(7))
                .andExpect(jsonPath("$.maxModuleProSemester").value(6));
        mvc.perform(get("/api/modulhandbuecher/{id}", b)).andExpect(jsonPath("$.studiengangId").value(sg));
    }

    @Test
    void neuesHandbuchIstEntwurf() throws Exception {
        anlegen(studiengang("Informatik"), "FPO 2026")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENTWURF"));
    }

    @Test
    void statusKannNichtEingegebenWerden() throws Exception {
        long sg = studiengang("Informatik");
        mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON).content("""
                        {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":6,"status":"VEROEFFENTLICHT"}"""
                        .formatted(sg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENTWURF"));
    }

    @Test
    void maxModuleProSemesterOhneAngabeIst6() throws Exception {
        long sg = studiengang("Informatik");
        mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON).content("""
                        {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":6}""".formatted(sg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maxModuleProSemester").value(6));
    }

    @Test
    void pflichtangabenUndGrenzen() throws Exception {
        mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.studiengangId").exists())
                .andExpect(jsonPath("$.felder.version").exists())
                .andExpect(jsonPath("$.felder.anzahlSemester").exists());
        long sg = studiengang("Informatik");
        mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON).content("""
                        {"studiengangId":%d,"version":"X","anzahlSemester":0,"maxModuleProSemester":0}""".formatted(sg)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.anzahlSemester").exists())
                .andExpect(jsonPath("$.felder.maxModuleProSemester").exists());
        anlegen(999999, "X").andExpect(status().isBadRequest());
    }

    @Test
    void versionDoppeltImSelbenStudiengang() throws Exception {
        long sg = studiengang("Informatik");
        anlegen(sg, "FPO 2026").andExpect(status().isCreated());
        long b = id(anlegen(sg, "FPO 2023").andExpect(status().isCreated()));

        anlegen(sg, "FPO 2026")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(put("/api/modulhandbuecher/{id}", b).contentType(MediaType.APPLICATION_JSON).content("""
                        {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":7}""".formatted(sg)))
                .andExpect(status().isConflict());
    }

    @Test
    void gleicheVersionInAnderemStudiengang() throws Exception {
        anlegen(studiengang("Informatik"), "FPO 2026").andExpect(status().isCreated());
        anlegen(studiengang("Maschinenbau"), "FPO 2026").andExpect(status().isCreated());
    }

    @Test
    void kopfdatenAendern() throws Exception {
        long sg = studiengang("Informatik");
        long hb = id(anlegen(sg, "FPO 2026").andExpect(status().isCreated()));

        mvc.perform(put("/api/modulhandbuecher/{id}", hb).contentType(MediaType.APPLICATION_JSON).content("""
                        {"studiengangId":%d,"version":"FPO 2026","pruefungsordnung":"FPO Mai 2026",
                         "gueltigAb":"2027-04-01","anzahlSemester":8,"maxModuleProSemester":5}""".formatted(sg)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pruefungsordnung").value("FPO Mai 2026"))
                .andExpect(jsonPath("$.anzahlSemester").value(8))
                .andExpect(jsonPath("$.maxModuleProSemester").value(5))
                .andExpect(jsonPath("$.status").value("ENTWURF"));
    }

    @Test
    void filterNachStudiengangUndStatus() throws Exception {
        long inf = studiengang("Informatik");
        long mb = studiengang("Maschinenbau");
        anlegen(inf, "FPO 2023").andExpect(status().isCreated());
        anlegen(inf, "FPO 2026").andExpect(status().isCreated());
        anlegen(mb, "FPO 2026").andExpect(status().isCreated());

        mvc.perform(get("/api/modulhandbuecher?studiengangId={sg}&sort=version,asc", inf))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].version", contains("FPO 2023", "FPO 2026")));
        mvc.perform(get("/api/modulhandbuecher?status=ENTWURF"))
                .andExpect(header().string("X-Total-Count", "3"));
        mvc.perform(get("/api/modulhandbuecher?status=VEROEFFENTLICHT"))
                .andExpect(header().string("X-Total-Count", "0"));
    }

    @Test
    void entwurfLoeschen() throws Exception {
        long hb = id(anlegen(studiengang("Informatik"), "FPO 2026").andExpect(status().isCreated()));

        mvc.perform(delete("/api/modulhandbuecher/{id}", hb))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("FPO 2026"));
        mvc.perform(get("/api/modulhandbuecher/{id}", hb)).andExpect(status().isNotFound());
    }

    long modul(String titel) throws Exception {
        return id(mvc.perform(post("/api/module").contentType(MediaType.APPLICATION_JSON).content("""
                {"titel":"%s","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel))).andExpect(status().isCreated()));
    }

    void zuordnen(long hb, long modul, int semester) throws Exception {
        mvc.perform(post("/api/modulzuordnungen").contentType(MediaType.APPLICATION_JSON).content("""
                        {"handbuchId":%d,"modulId":%d,"studiensemester":%d,"art":"PFLICHT"}""".formatted(hb, modul, semester)))
                .andExpect(status().isCreated());
    }

    ResultActions aendern(long sg, long hb, int anzahlSemester, int max) throws Exception {
        return mvc.perform(put("/api/modulhandbuecher/{id}", hb).contentType(MediaType.APPLICATION_JSON).content("""
                {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":%d,"maxModuleProSemester":%d}"""
                .formatted(sg, anzahlSemester, max)));
    }

    @Test
    void anzahlSemesterUnterDieBelegungSenken() throws Exception {
        long sg = studiengang("Informatik");
        long hb = id(anlegen(sg, "FPO 2026").andExpect(status().isCreated()));
        zuordnen(hb, modul("M"), 7);

        aendern(sg, hb, 6, 6)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher/{id}", hb)).andExpect(jsonPath("$.anzahlSemester").value(7));
        aendern(sg, hb, 8, 6).andExpect(status().isOk());
    }

    @Test
    void maxModuleProSemesterUnterDieBelegungSenken() throws Exception {
        long sg = studiengang("Informatik");
        long hb = id(anlegen(sg, "FPO 2026").andExpect(status().isCreated()));
        zuordnen(hb, modul("A"), 2);
        zuordnen(hb, modul("B"), 2);
        zuordnen(hb, modul("C"), 3);

        aendern(sg, hb, 7, 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher/{id}", hb)).andExpect(jsonPath("$.maxModuleProSemester").value(6));
        aendern(sg, hb, 7, 2).andExpect(status().isOk());
    }

    @Test
    void handbuchMitZuordnungenLoeschen() throws Exception {
        long sg = studiengang("Informatik");
        long hb = id(anlegen(sg, "FPO 2026").andExpect(status().isCreated()));
        long m = modul("M");
        zuordnen(hb, m, 1);

        mvc.perform(delete("/api/modulhandbuecher/{id}", hb)).andExpect(status().isOk());
        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", hb)).andExpect(header().string("X-Total-Count", "0"));
        mvc.perform(get("/api/module/{id}", m)).andExpect(status().isOk());
    }

    @Test
    void unbekannteIdLiefert404() throws Exception {
        mvc.perform(get("/api/modulhandbuecher/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/modulhandbuecher/999999")).andExpect(status().isNotFound());
    }
}
