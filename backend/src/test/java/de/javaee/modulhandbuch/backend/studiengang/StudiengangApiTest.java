package de.javaee.modulhandbuch.backend.studiengang;

import static org.hamcrest.Matchers.contains;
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
import org.springframework.transaction.annotation.Transactional;

/** Spec studiengaenge (FA-01) und Listenkonventionen der Spec rest-api (FA-08). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudiengangApiTest {

    @Autowired
    MockMvc mvc;

    long anlegen(String name, String abschluss, int gesamtCredits) throws Exception {
        String json = mvc.perform(post("/api/studiengaenge").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","abschluss":"%s","gesamtCredits":%d}""".formatted(name, abschluss, gesamtCredits)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void studiengangAnlegen() throws Exception {
        long id = anlegen("Angewandte Informatik", "Bachelor of Science", 180);

        mvc.perform(get("/api/studiengaenge/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Angewandte Informatik"))
                .andExpect(jsonPath("$.abschluss").value("Bachelor of Science"))
                .andExpect(jsonPath("$.gesamtCredits").value(180));
        mvc.perform(get("/api/studiengaenge"))
                .andExpect(jsonPath("$[*].id", contains((int) id)));
    }

    @Test
    void studiengangAendern() throws Exception {
        long id = anlegen("Informatik", "Bachelor of Science", 180);

        mvc.perform(put("/api/studiengaenge/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Angewandte Informatik","abschluss":"Bachelor of Science","gesamtCredits":210}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Angewandte Informatik"));
        mvc.perform(get("/api/studiengaenge/{id}", id))
                .andExpect(jsonPath("$.name").value("Angewandte Informatik"))
                .andExpect(jsonPath("$.gesamtCredits").value(210));
    }

    @Test
    void pflichtangabenFehlen() throws Exception {
        mvc.perform(post("/api/studiengaenge").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.felder.name").exists())
                .andExpect(jsonPath("$.felder.abschluss").exists())
                .andExpect(jsonPath("$.felder.gesamtCredits").exists());
        mvc.perform(post("/api/studiengaenge").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"X","abschluss":"Y","gesamtCredits":0}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.gesamtCredits").exists());
        mvc.perform(get("/api/studiengaenge")).andExpect(header().string("X-Total-Count", "0"));
    }

    @Test
    void studiengangOhneHandbuecherLoeschen() throws Exception {
        long id = anlegen("Informatik", "Bachelor of Science", 180);

        mvc.perform(delete("/api/studiengaenge/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Informatik"));
        mvc.perform(get("/api/studiengaenge/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void studiengangMitHandbuechernLoeschen() throws Exception {
        long id = anlegen("Informatik", "Bachelor of Science", 180);
        mvc.perform(post("/api/modulhandbuecher").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studiengangId\":%d,\"version\":\"FPO 2026\",\"anzahlSemester\":6}".formatted(id)))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/studiengaenge/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(get("/api/studiengaenge/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/api/modulhandbuecher?studiengangId={id}", id))
                .andExpect(header().string("X-Total-Count", "1"));
    }

    @Test
    void unbekannteIdLiefert404() throws Exception {
        mvc.perform(get("/api/studiengaenge/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.meldung").isString());
        mvc.perform(put("/api/studiengaenge/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"X","abschluss":"Y","gesamtCredits":180}"""))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/studiengaenge/999999")).andExpect(status().isNotFound());
    }

    @Test
    void paginierungSortierungUndGesamtzahl() throws Exception {
        for (int i = 1; i <= 25; i++) {
            anlegen("Studiengang %02d".formatted(i), "B.Sc.", 180);
        }

        mvc.perform(get("/api/studiengaenge?page=1&size=10&sort=name,asc"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "25"))
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].name").value("Studiengang 11"))
                .andExpect(jsonPath("$[9].name").value("Studiengang 20"));
        mvc.perform(get("/api/studiengaenge?page=0&size=3&sort=name,desc"))
                .andExpect(jsonPath("$[*].name", contains("Studiengang 25", "Studiengang 24", "Studiengang 23")));
    }

    @Test
    void ungueltigeListenparameter() throws Exception {
        mvc.perform(get("/api/studiengaenge?sort=gibtEsNicht,asc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/studiengaenge?size=201")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/studiengaenge?page=-1")).andExpect(status().isBadRequest());
    }

    @Test
    void mehrereObjektePerIds() throws Exception {
        long a = anlegen("A", "B.Sc.", 180);
        anlegen("B", "B.Sc.", 180);
        long c = anlegen("C", "M.Sc.", 120);

        mvc.perform(get("/api/studiengaenge?ids={a},{c}", a, c))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].name", contains("A", "C")));
    }

    @Test
    void freitextsuche() throws Exception {
        anlegen("Angewandte Informatik", "B.Sc.", 180);
        anlegen("Maschinenbau", "B.Eng.", 210);

        mvc.perform(get("/api/studiengaenge?q=informatik"))
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$[0].name").value("Angewandte Informatik"));
    }
}
