package de.javaee.modulhandbuch.backend.zuordnung;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

/** Studienverlaufsplan: abgeleitet aus den Zuordnungen, mit Credit-Summen und Notengewicht (FA-04, NFA-02). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudienverlaufsplanApiTest {

    @Autowired
    MockMvc mvc;

    long studiengang;
    long handbuch;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    ResultActions post(String url, String body) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    long modul(String titel, int credits) throws Exception {
        return id(post("/api/module", """
                {"titel":"%s","credits":%d,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel, credits)).andExpect(status().isCreated()));
    }

    long zuordnen(long modul, int semester, String art, String richtung) throws Exception {
        return id(post("/api/modulzuordnungen", """
                {"handbuchId":%d,"modulId":%d,"studiensemester":%d,"art":"%s","studienrichtung":%s,"position":99}"""
                .formatted(handbuch, modul, semester, art, richtung == null ? "null" : "\"" + richtung + "\""))
                .andExpect(status().isCreated()));
    }

    @BeforeEach
    void setUp() throws Exception {
        studiengang = id(post("/api/studiengaenge", """
                {"name":"Informatik","abschluss":"B.Sc.","gesamtCredits":180}""").andExpect(status().isCreated()));
        handbuch = id(post("/api/modulhandbuecher", """
                {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":3}""".formatted(studiengang))
                .andExpect(status().isCreated()));
    }

    @Test
    void planJeSemesterMitCreditSumme() throws Exception {
        long a = modul("Mathematik 1", 5);
        long b = modul("Programmierung 1", 5);
        long c = modul("Grundlagen", 10);
        long d = modul("KI", 6);
        zuordnen(a, 1, "PFLICHT", null);
        zuordnen(b, 1, "PFLICHT", null);
        zuordnen(c, 1, "PFLICHT", null);
        long zd = zuordnen(d, 3, "WAHLPFLICHT", "Künstliche Intelligenz");

        mvc.perform(get("/api/modulhandbuecher/{id}/studienverlaufsplan", handbuch))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.handbuchId").value(handbuch))
                .andExpect(jsonPath("$.semester", hasSize(3)))
                .andExpect(jsonPath("$.semester[*].studiensemester", contains(1, 2, 3)))
                .andExpect(jsonPath("$.semester[0].creditsSumme").value(20))
                .andExpect(jsonPath("$.semester[0].module[*].titel", contains("Mathematik 1", "Programmierung 1", "Grundlagen")))
                .andExpect(jsonPath("$.semester[0].module[*].credits", contains(5, 5, 10)))
                .andExpect(jsonPath("$.semester[1].creditsSumme").value(0))
                .andExpect(jsonPath("$.semester[1].module", hasSize(0)))
                .andExpect(jsonPath("$.semester[2].module[0].zuordnungId").value(zd))
                .andExpect(jsonPath("$.semester[2].module[0].modulId").value(d))
                .andExpect(jsonPath("$.semester[2].module[0].art").value("WAHLPFLICHT"))
                .andExpect(jsonPath("$.semester[2].module[0].studienrichtung").value("Künstliche Intelligenz"));
    }

    @Test
    void notengewichtAusCreditsUndGesamtCredits() throws Exception {
        zuordnen(modul("M", 5), 1, "PFLICHT", null);

        mvc.perform(get("/api/modulhandbuecher/{id}/studienverlaufsplan", handbuch))
                .andExpect(jsonPath("$.semester[0].module[0].notengewicht", closeTo(5.0 / 180, 1e-9), Double.class));
    }

    @Test
    void notengewichtFolgtDenGesamtCredits() throws Exception {
        zuordnen(modul("M", 6), 1, "PFLICHT", null);
        mvc.perform(put("/api/studiengaenge/{id}", studiengang).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Informatik","abschluss":"B.Sc.","gesamtCredits":210}"""))
                .andExpect(status().isOk());

        mvc.perform(get("/api/modulhandbuecher/{id}/studienverlaufsplan", handbuch))
                .andExpect(jsonPath("$.semester[0].module[0].notengewicht", closeTo(6.0 / 210, 1e-9), Double.class));
    }

    @Test
    void planFolgtDenZuordnungen() throws Exception {
        long m = modul("M", 5);
        long z = zuordnen(m, 1, "PFLICHT", null);
        mvc.perform(put("/api/modulzuordnungen/{id}", z).contentType(MediaType.APPLICATION_JSON).content("""
                        {"handbuchId":%d,"modulId":%d,"studiensemester":2,"art":"PFLICHT"}""".formatted(handbuch, m)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/modulhandbuecher/{id}/studienverlaufsplan", handbuch))
                .andExpect(jsonPath("$.semester[0].creditsSumme").value(0))
                .andExpect(jsonPath("$.semester[1].creditsSumme").value(5));

        mvc.perform(delete("/api/modulzuordnungen/{id}", z)).andExpect(status().isOk());
        mvc.perform(get("/api/modulhandbuecher/{id}/studienverlaufsplan", handbuch))
                .andExpect(jsonPath("$.semester[1].creditsSumme").value(0));
    }

    @Test
    void unbekanntesHandbuch() throws Exception {
        mvc.perform(get("/api/modulhandbuecher/999999/studienverlaufsplan")).andExpect(status().isNotFound());
    }
}
