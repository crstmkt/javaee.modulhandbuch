package de.javaee.modulhandbuch.backend.literatur;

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
import org.springframework.transaction.annotation.Transactional;

/** Spec dozenten-literatur (FA-09), Teil Literatur. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LiteraturApiTest {

    @Autowired
    MockMvc mvc;

    long anlegen(String json) throws Exception {
        String antwort = mvc.perform(post("/api/literatur").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(antwort, "$.id")).longValue();
    }

    @Test
    void literaturMitAllenAngabenAnlegen() throws Exception {
        long id = anlegen("""
                {"autoren":"Papula, L.","titel":"Mathematik für Ingenieure und Naturwissenschaftler",
                 "jahr":2024,"auflage":"16., überarb. u. erw. Auflage","verlag":"Springer Fachmedien Wiesbaden"}""");

        mvc.perform(get("/api/literatur/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autoren").value("Papula, L."))
                .andExpect(jsonPath("$.titel").value("Mathematik für Ingenieure und Naturwissenschaftler"))
                .andExpect(jsonPath("$.jahr").value(2024))
                .andExpect(jsonPath("$.auflage").value("16., überarb. u. erw. Auflage"))
                .andExpect(jsonPath("$.verlag").value("Springer Fachmedien Wiesbaden"));
    }

    @Test
    void jahrAuflageUndVerlagSindOptional() throws Exception {
        long id = anlegen("""
                {"autoren":"Knuth, D. E.","titel":"The Art of Computer Programming"}""");

        mvc.perform(get("/api/literatur/{id}", id))
                .andExpect(jsonPath("$.jahr").doesNotExist())
                .andExpect(jsonPath("$.auflage").doesNotExist())
                .andExpect(jsonPath("$.verlag").doesNotExist());
    }

    @Test
    void autorenUndTitelSindPflicht() throws Exception {
        mvc.perform(post("/api/literatur").contentType(MediaType.APPLICATION_JSON).content("{\"jahr\":2020}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.autoren").exists())
                .andExpect(jsonPath("$.felder.titel").exists());
    }

    @Test
    void literaturAendern() throws Exception {
        long id = anlegen("""
                {"autoren":"Papula, L.","titel":"Mathematik 1","jahr":2018}""");

        mvc.perform(put("/api/literatur/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"autoren":"Papula, L.","titel":"Mathematik 1","jahr":2024,"verlag":"Springer"}"""))
                .andExpect(status().isOk());
        mvc.perform(get("/api/literatur/{id}", id))
                .andExpect(jsonPath("$.jahr").value(2024))
                .andExpect(jsonPath("$.verlag").value("Springer"));
    }

    @Test
    void unbenutzteLiteraturLoeschen() throws Exception {
        long id = anlegen("""
                {"autoren":"Papula, L.","titel":"Mathematik 1"}""");

        mvc.perform(delete("/api/literatur/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titel").value("Mathematik 1"));
        mvc.perform(get("/api/literatur/{id}", id)).andExpect(status().isNotFound());
    }

    // Löschschutz bei Verwendung in einem Modul: siehe ModulApiTest

    @Test
    void sucheFuerAuswahlfelder() throws Exception {
        anlegen("""
                {"autoren":"Papula, L.","titel":"Mathematik für Ingenieure"}""");
        anlegen("""
                {"autoren":"Cormen, T. H.","titel":"Algorithmen - Eine Einführung"}""");

        mvc.perform(get("/api/literatur?q=papula"))
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$[*].autoren", contains("Papula, L.")));
        mvc.perform(get("/api/literatur?q=algorithmen"))
                .andExpect(jsonPath("$[*].autoren", contains("Cormen, T. H.")));
    }
}
