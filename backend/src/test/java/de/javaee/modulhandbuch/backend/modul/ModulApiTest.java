package de.javaee.modulhandbuch.backend.modul;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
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

/** Spec module (FA-03), Löschschutz für Dozenten und Literatur (FA-09). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ModulApiTest {

    @Autowired
    MockMvc mvc;

    long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    long dozent(String nachname) throws Exception {
        return id(mvc.perform(post("/api/dozenten").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nachname\":\"%s\"}".formatted(nachname))).andExpect(status().isCreated()));
    }

    long literatur(String titel) throws Exception {
        return id(mvc.perform(post("/api/literatur").contentType(MediaType.APPLICATION_JSON)
                .content("{\"autoren\":\"Papula, L.\",\"titel\":\"%s\"}".formatted(titel))).andExpect(status().isCreated()));
    }

    static String minimal(String titel) {
        return """
                {"titel":"%s","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}"""
                .formatted(titel);
    }

    ResultActions anlegen(String json) throws Exception {
        return mvc.perform(post("/api/module").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void modulMitAllenFeldernAnlegen() throws Exception {
        long id = id(anlegen("""
                {"kennnummer":"INF-101","titel":"Mathematik für Informatiker 1","credits":5,"workload":125,
                 "kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"JEDES_SEMESTER",
                 "lernergebnisse":"L","inhalte":"I","lehrUndLernformen":"LL","formaleVoraussetzungen":"FV",
                 "inhaltlicheVoraussetzungen":"IV","pruefungsform":"Klausur","pruefungsvorleistung":"PV",
                 "vergabeVoraussetzungen":"VV","verwendung":"V","sonstiges":"S"}""").andExpect(status().isCreated()));

        mvc.perform(get("/api/module/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kennnummer").value("INF-101"))
                .andExpect(jsonPath("$.titel").value("Mathematik für Informatiker 1"))
                .andExpect(jsonPath("$.credits").value(5))
                .andExpect(jsonPath("$.workload").value(125))
                .andExpect(jsonPath("$.kontaktzeit").value(18))
                .andExpect(jsonPath("$.dauerSemester").value(1))
                .andExpect(jsonPath("$.haeufigkeit").value("JEDES_SEMESTER"))
                .andExpect(jsonPath("$.lernergebnisse").value("L"))
                .andExpect(jsonPath("$.inhalte").value("I"))
                .andExpect(jsonPath("$.lehrUndLernformen").value("LL"))
                .andExpect(jsonPath("$.formaleVoraussetzungen").value("FV"))
                .andExpect(jsonPath("$.inhaltlicheVoraussetzungen").value("IV"))
                .andExpect(jsonPath("$.pruefungsform").value("Klausur"))
                .andExpect(jsonPath("$.pruefungsvorleistung").value("PV"))
                .andExpect(jsonPath("$.vergabeVoraussetzungen").value("VV"))
                .andExpect(jsonPath("$.verwendung").value("V"))
                .andExpect(jsonPath("$.sonstiges").value("S"));
    }

    @Test
    void langeTexteWerdenGespeichert() throws Exception {
        String lang = "x".repeat(5000);
        long id = id(anlegen("""
                {"titel":"Lang","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,
                 "haeufigkeit":"WINTERSEMESTER","inhalte":"%s"}""".formatted(lang)).andExpect(status().isCreated()));
        mvc.perform(get("/api/module/{id}", id)).andExpect(jsonPath("$.inhalte").value(lang));
    }

    @Test
    void lehrveranstaltungenWerdenMitDemModulGespeichertUndErsetzt() throws Exception {
        long id = id(anlegen("""
                {"titel":"Programmierung 1","credits":5,"workload":125,"kontaktzeit":45,"dauerSemester":1,
                 "haeufigkeit":"WINTERSEMESTER","lehrveranstaltungen":[
                   {"art":"Vorlesung","sws":2,"gruppengroesse":120},
                   {"art":"Praktikum","sws":1.5,"gruppengroesse":20}]}""").andExpect(status().isCreated()));

        mvc.perform(get("/api/module/{id}", id))
                .andExpect(jsonPath("$.lehrveranstaltungen", hasSize(2)))
                .andExpect(jsonPath("$.lehrveranstaltungen[*].art", contains("Vorlesung", "Praktikum")))
                .andExpect(jsonPath("$.lehrveranstaltungen[1].sws").value(1.5))
                .andExpect(jsonPath("$.lehrveranstaltungen[0].id").isNumber())
                .andExpect(jsonPath("$.lehrveranstaltungen[0].kontaktzeit").doesNotExist())
                .andExpect(jsonPath("$.kontaktzeit").value(45));

        mvc.perform(put("/api/module/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"titel":"Programmierung 1","credits":5,"workload":125,"kontaktzeit":45,"dauerSemester":1,
                         "haeufigkeit":"WINTERSEMESTER","lehrveranstaltungen":[{"art":"Übung","sws":2}]}"""))
                .andExpect(status().isOk());
        mvc.perform(get("/api/module/{id}", id))
                .andExpect(jsonPath("$.lehrveranstaltungen", hasSize(1)))
                .andExpect(jsonPath("$.lehrveranstaltungen[0].art").value("Übung"))
                .andExpect(jsonPath("$.lehrveranstaltungen[0].gruppengroesse").doesNotExist());
    }

    @Test
    void pflichtfelderFehlen() throws Exception {
        anlegen("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.titel").exists())
                .andExpect(jsonPath("$.felder.credits").exists())
                .andExpect(jsonPath("$.felder.workload").exists())
                .andExpect(jsonPath("$.felder.kontaktzeit").exists())
                .andExpect(jsonPath("$.felder.dauerSemester").exists())
                .andExpect(jsonPath("$.felder.haeufigkeit").exists());
        anlegen("""
                {"titel":"X","credits":-1,"workload":125,"kontaktzeit":18,"dauerSemester":0,"haeufigkeit":"WINTERSEMESTER"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.credits").exists())
                .andExpect(jsonPath("$.felder.dauerSemester").exists());
        anlegen("""
                {"titel":"X","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "lehrveranstaltungen":[{"sws":2}]}""")
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/module")).andExpect(header().string("X-Total-Count", "0"));
    }

    @Test
    void titelDoppelt() throws Exception {
        anlegen(minimal("Mathematik 1")).andExpect(status().isCreated());
        long zweites = id(anlegen(minimal("Mathematik 2")).andExpect(status().isCreated()));

        anlegen(minimal("Mathematik 1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(put("/api/module/{id}", zweites).contentType(MediaType.APPLICATION_JSON).content(minimal("Mathematik 1")))
                .andExpect(status().isConflict());
    }

    @Test
    void ohneKennnummerMehrfachErlaubt() throws Exception {
        anlegen(minimal("A")).andExpect(status().isCreated());
        anlegen(minimal("B")).andExpect(status().isCreated());
        anlegen("""
                {"kennnummer":"","titel":"C","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kennnummer").doesNotExist());
        anlegen("""
                {"kennnummer":"","titel":"D","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}""")
                .andExpect(status().isCreated());
    }

    @Test
    void kennnummerDoppelt() throws Exception {
        String mit = """
                {"kennnummer":"INF-1","titel":"%s","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}""";
        anlegen(mit.formatted("A")).andExpect(status().isCreated());
        long b = id(anlegen(minimal("B")).andExpect(status().isCreated()));

        anlegen(mit.formatted("C")).andExpect(status().isConflict());
        mvc.perform(put("/api/module/{id}", b).contentType(MediaType.APPLICATION_JSON).content(mit.formatted("B")))
                .andExpect(status().isConflict());
    }

    @Test
    void eigenenTitelUndKennnummerBehaltenIstKeinKonflikt() throws Exception {
        String json = """
                {"kennnummer":"INF-1","titel":"A","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}""";
        long a = id(anlegen(json).andExpect(status().isCreated()));
        mvc.perform(put("/api/module/{id}", a).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    @Test
    void selbststudiumWirdBerechnet() throws Exception {
        long id = id(anlegen(minimal("M")).andExpect(status().isCreated()));

        mvc.perform(get("/api/module/{id}", id))
                .andExpect(jsonPath("$.selbststudium").value(107))
                .andExpect(jsonPath("$.notengewicht").doesNotExist());
        // selbststudium kann nicht eingegeben werden: ein mitgesendeter Wert wird ignoriert
        mvc.perform(put("/api/module/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"titel":"M","credits":5,"workload":125,"kontaktzeit":30,"dauerSemester":1,
                         "haeufigkeit":"WINTERSEMESTER","selbststudium":1}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.selbststudium").value(95));
    }

    @Test
    void dozentenUndLiteraturWerdenReferenziert() throws Exception {
        long mb = dozent("Müller");
        long l1 = dozent("Schmidt");
        long l2 = dozent("Weber");
        long lit = literatur("Mathematik 1");

        long id = id(anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "modulbeauftragterId":%d,"lehrendeIds":[%d,%d],"literaturIds":[%d]}""".formatted(mb, l1, l2, lit))
                .andExpect(status().isCreated()));

        mvc.perform(get("/api/module/{id}", id))
                .andExpect(jsonPath("$.modulbeauftragterId").value(mb))
                .andExpect(jsonPath("$.lehrendeIds", containsInAnyOrder((int) l1, (int) l2)))
                .andExpect(jsonPath("$.literaturIds", contains((int) lit)));
        mvc.perform(get("/api/dozenten")).andExpect(header().string("X-Total-Count", "3"));
        mvc.perform(get("/api/literatur")).andExpect(header().string("X-Total-Count", "1"));
    }

    @Test
    void unbekannterDozentIstUngueltig() throws Exception {
        anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "modulbeauftragterId":999999}""")
                .andExpect(status().isBadRequest());
        anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "literaturIds":[999999]}""")
                .andExpect(status().isBadRequest());
    }

    @Test
    void nichtZugeordnetesModulLoeschen() throws Exception {
        long id = id(anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "lehrveranstaltungen":[{"art":"Vorlesung","sws":2}]}""").andExpect(status().isCreated()));

        mvc.perform(delete("/api/module/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titel").value("M"));
        mvc.perform(get("/api/module/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void zugeordnetesModulLoeschen() throws Exception {
        long modul = id(anlegen("""
                {"titel":"Mathematik 1","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER"}""")
                .andExpect(status().isCreated()));
        long sg = id(mvc.perform(post("/api/studiengaenge").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Informatik\",\"abschluss\":\"B.Sc.\",\"gesamtCredits\":180}")));
        long hb = id(mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON)
                .content("{\"studiengangId\":%d,\"version\":\"FPO 2026\",\"anzahlSemester\":6}".formatted(sg))));
        mvc.perform(post("/api/modulzuordnungen").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"handbuchId\":%d,\"modulId\":%d,\"studiensemester\":1,\"art\":\"PFLICHT\"}".formatted(hb, modul)))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/module/{id}", modul))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/module/{id}", modul)).andExpect(status().isOk());
    }

    @Test
    void dozentInVerwendungKannNichtGeloeschtWerden() throws Exception {
        long mb = dozent("Müller");
        long lehrend = dozent("Schmidt");
        anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "modulbeauftragterId":%d,"lehrendeIds":[%d]}""".formatted(mb, lehrend)).andExpect(status().isCreated());

        mvc.perform(delete("/api/dozenten/{id}", mb))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(delete("/api/dozenten/{id}", lehrend)).andExpect(status().isConflict());
        mvc.perform(get("/api/dozenten/{id}", mb)).andExpect(status().isOk());
    }

    @Test
    void literaturInVerwendungKannNichtGeloeschtWerden() throws Exception {
        long lit = literatur("Mathematik 1");
        anlegen("""
                {"titel":"M","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "literaturIds":[%d]}""".formatted(lit)).andExpect(status().isCreated());

        mvc.perform(delete("/api/literatur/{id}", lit)).andExpect(status().isConflict());
        mvc.perform(get("/api/literatur/{id}", lit)).andExpect(status().isOk());
    }

    @Test
    void aenderungEinesDozentenIstInAllenModulenSichtbar() throws Exception {
        long d = dozent("Müller");
        // Module verweisen nur per ID; der Name wird beim Dozenten gepflegt
        long m1 = id(anlegen("""
                {"titel":"A","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "lehrendeIds":[%d]}""".formatted(d)).andExpect(status().isCreated()));
        long m2 = id(anlegen("""
                {"titel":"B","credits":5,"workload":125,"kontaktzeit":18,"dauerSemester":1,"haeufigkeit":"WINTERSEMESTER",
                 "lehrendeIds":[%d]}""".formatted(d)).andExpect(status().isCreated()));
        mvc.perform(put("/api/dozenten/{id}", d).contentType(MediaType.APPLICATION_JSON).content("{\"nachname\":\"Meyer\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/module/{id}", m1)).andExpect(jsonPath("$.lehrendeIds", contains((int) d)));
        mvc.perform(get("/api/module/{id}", m2)).andExpect(jsonPath("$.lehrendeIds", contains((int) d)));
        mvc.perform(get("/api/dozenten?ids={id}", d)).andExpect(jsonPath("$[0].nachname").value("Meyer"));
    }

    @Test
    void listeMitSucheUndSortierung() throws Exception {
        anlegen(minimal("Mathematik 2")).andExpect(status().isCreated());
        anlegen(minimal("Mathematik 1")).andExpect(status().isCreated());
        anlegen(minimal("Programmierung")).andExpect(status().isCreated());

        mvc.perform(get("/api/module?q=mathe&sort=titel,asc"))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].titel", contains("Mathematik 1", "Mathematik 2")));
    }
}
