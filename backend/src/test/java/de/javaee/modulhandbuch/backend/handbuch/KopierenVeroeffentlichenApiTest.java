package de.javaee.modulhandbuch.backend.handbuch;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** Spec modulhandbuecher: Kopieren (Prototype), Veröffentlichen und Sperre veröffentlichter Handbücher (FA-02). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KopierenVeroeffentlichenApiTest {

    @Autowired
    MockMvc mvc;

    long sg;
    long original;
    long m1;
    long m2;
    long m3;
    long z1;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    ResultActions json(MockHttpServletRequestBuilder b, String body) throws Exception {
        return mvc.perform(b.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    long modul(String titel) throws Exception {
        return id(json(post("/api/module"), """
                {"titel":"%s","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel)).andExpect(status().isCreated()));
    }

    long zuordnen(long hb, long modul, int semester, String art, String richtung) throws Exception {
        return id(json(post("/api/modulzuordnungen"), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":%d,"art":"%s","studienrichtung":%s}"""
                .formatted(hb, modul, semester, art, richtung == null ? "null" : "\"" + richtung + "\""))
                .andExpect(status().isCreated()));
    }

    ResultActions kopieren(long hb, String version) throws Exception {
        return json(post("/api/modulhandbuecher/{id}/kopie", hb), "{\"version\":\"%s\"}".formatted(version));
    }

    ResultActions veroeffentlichen(long hb) throws Exception {
        return mvc.perform(post("/api/modulhandbuecher/{id}/veroeffentlichung", hb));
    }

    List<Integer> modulIds(long hb) throws Exception {
        return JsonPath.read(mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", hb))
                .andReturn().getResponse().getContentAsString(), "$[*].modulId");
    }

    @BeforeEach
    void setUp() throws Exception {
        sg = id(json(post("/api/studiengaenge"), """
                {"name":"Informatik","abschluss":"B.Sc.","gesamtCredits":180}""").andExpect(status().isCreated()));
        original = id(json(post("/api/modulhandbuecher"), """
                {"studiengangId":%d,"version":"FPO 2026","pruefungsordnung":"FPO März 2026","gueltigAb":"2026-10-01",
                 "anzahlSemester":6,"maxModuleProSemester":5}""".formatted(sg)).andExpect(status().isCreated()));
        m1 = modul("Mathematik 1");
        m2 = modul("Programmierung 1");
        m3 = modul("KI");
        z1 = zuordnen(original, m1, 1, "PFLICHT", null);
        zuordnen(original, m2, 1, "PFLICHT", null);
        zuordnen(original, m3, 5, "WAHLPFLICHT", "Künstliche Intelligenz");
    }

    // --- Kopieren ---

    @Test
    void kopieHatNeueZuordnungenAufDieselbenModule() throws Exception {
        long kopie = id(kopieren(original, "FPO 2027")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.version").value("FPO 2027"))
                .andExpect(jsonPath("$.status").value("ENTWURF"))
                .andExpect(jsonPath("$.studiengangId").value(sg))
                .andExpect(jsonPath("$.pruefungsordnung").value("FPO März 2026"))
                .andExpect(jsonPath("$.anzahlSemester").value(6))
                .andExpect(jsonPath("$.maxModuleProSemester").value(5)));

        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}&sort=studiensemester,asc", kopie))
                .andExpect(header().string("X-Total-Count", "3"))
                .andExpect(jsonPath("$[*].modulId", containsInAnyOrder((int) m1, (int) m2, (int) m3)))
                .andExpect(jsonPath("$[*].id", not(contains((int) z1))))
                .andExpect(jsonPath("$[2].studiensemester").value(5))
                .andExpect(jsonPath("$[2].art").value("WAHLPFLICHT"))
                .andExpect(jsonPath("$[2].studienrichtung").value("Künstliche Intelligenz"));
        // keine Module kopiert
        mvc.perform(get("/api/module")).andExpect(header().string("X-Total-Count", "3"));
    }

    @Test
    void aenderungenAnDerKopieLassenDasOriginalUnveraendert() throws Exception {
        long kopie = id(kopieren(original, "FPO 2027").andExpect(status().isCreated()));
        List<Integer> vorher = modulIds(original);

        List<Number> treffer = JsonPath.read(mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", kopie))
                .andReturn().getResponse().getContentAsString(), "$[?(@.modulId == %d)].id".formatted(m1));
        long zKopieM1 = treffer.get(0).longValue();
        json(put("/api/modulzuordnungen/{id}", zKopieM1), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":2,"art":"PFLICHT"}""".formatted(kopie, m1))
                .andExpect(status().isOk());
        zuordnen(kopie, modul("Neu"), 3, "PFLICHT", null);
        mvc.perform(delete("/api/modulzuordnungen/{id}", zKopieM1)).andExpect(status().isOk());

        mvc.perform(get("/api/modulzuordnungen/{id}", z1)).andExpect(jsonPath("$.studiensemester").value(1));
        org.assertj.core.api.Assertions.assertThat(modulIds(original)).isEqualTo(vorher);
    }

    @Test
    void versionDerKopieMussEindeutigSein() throws Exception {
        kopieren(original, "FPO 2026")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher?studiengangId={sg}", sg)).andExpect(header().string("X-Total-Count", "1"));
    }

    @Test
    void kopieOhneVersion() throws Exception {
        json(post("/api/modulhandbuecher/{id}/kopie", original), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.version").exists());
        kopieren(999999, "X").andExpect(status().isNotFound());
    }

    @Test
    void veroeffentlichtesHandbuchKopieren() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());
        long kopie = id(kopieren(original, "FPO 2027")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENTWURF")));
        zuordnen(kopie, modul("Neu"), 2, "PFLICHT", null);
    }

    // --- Veröffentlichen ---

    @Test
    void handbuchVeroeffentlichen() throws Exception {
        veroeffentlichen(original)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VEROEFFENTLICHT"));
        mvc.perform(get("/api/modulhandbuecher/{id}", original)).andExpect(jsonPath("$.status").value("VEROEFFENTLICHT"));
    }

    @Test
    void bereitsVeroeffentlicht() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());
        veroeffentlichen(original)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
    }

    @Test
    void ohneZuordnungNichtVeroeffentlichen() throws Exception {
        long leer = id(json(post("/api/modulhandbuecher"), """
                {"studiengangId":%d,"version":"Leer","anzahlSemester":6}""".formatted(sg)).andExpect(status().isCreated()));
        veroeffentlichen(leer)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher/{id}", leer)).andExpect(jsonPath("$.status").value("ENTWURF"));
        veroeffentlichen(999999).andExpect(status().isNotFound());
    }

    @Test
    void statusLaesstSichNichtZuruecksetzen() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());
        // Status ist kein Eingabefeld; auch ein PUT mit status ENTWURF ändert nichts (und ist gesperrt)
        json(put("/api/modulhandbuecher/{id}", original), """
                {"studiengangId":%d,"version":"FPO 2026","anzahlSemester":6,"status":"ENTWURF"}""".formatted(sg))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/modulhandbuecher/{id}", original)).andExpect(jsonPath("$.status").value("VEROEFFENTLICHT"));
    }

    // --- Sperre ---

    @Test
    void kopfdatenEinesVeroeffentlichtenHandbuchsAendern() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());
        json(put("/api/modulhandbuecher/{id}", original), """
                {"studiengangId":%d,"version":"FPO 2026","pruefungsordnung":"Neu","gueltigAb":"2026-10-01",
                 "anzahlSemester":6,"maxModuleProSemester":5}""".formatted(sg))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher/{id}", original)).andExpect(jsonPath("$.pruefungsordnung").value("FPO März 2026"));
    }

    @Test
    void veroeffentlichtesHandbuchLoeschen() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());
        mvc.perform(delete("/api/modulhandbuecher/{id}", original))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/modulhandbuecher/{id}", original)).andExpect(status().isOk());
        mvc.perform(get("/api/modulzuordnungen?handbuchId={hb}", original)).andExpect(header().string("X-Total-Count", "3"));
    }

    @Test
    void zuordnungenEinesVeroeffentlichtenHandbuchsAendern() throws Exception {
        veroeffentlichen(original).andExpect(status().isOk());

        long neu = modul("Neu");
        json(post("/api/modulzuordnungen"), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":2,"art":"PFLICHT"}""".formatted(original, neu))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        json(put("/api/modulzuordnungen/{id}", z1), """
                {"handbuchId":%d,"modulId":%d,"studiensemester":2,"art":"PFLICHT"}""".formatted(original, m1))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/modulzuordnungen/{id}", z1)).andExpect(status().isConflict());
        mvc.perform(get("/api/modulzuordnungen/{id}", z1)).andExpect(jsonPath("$.studiensemester").value(1));
    }
}
