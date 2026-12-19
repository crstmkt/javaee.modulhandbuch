package de.javaee.modulhandbuch.backend.dozent;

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

/** Spec dozenten-literatur (FA-09), Teil Dozenten. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DozentApiTest {

    @Autowired
    MockMvc mvc;

    long anlegen(String titel, String vorname, String nachname) throws Exception {
        String json = mvc.perform(post("/api/dozenten").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titel":"%s","vorname":"%s","nachname":"%s"}""".formatted(titel, vorname, nachname)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void dozentAnlegen() throws Exception {
        long id = anlegen("Prof. Dr.", "Anna", "Müller");

        mvc.perform(get("/api/dozenten/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titel").value("Prof. Dr."))
                .andExpect(jsonPath("$.vorname").value("Anna"))
                .andExpect(jsonPath("$.nachname").value("Müller"));
    }

    @Test
    void nachnameIstPflicht() throws Exception {
        mvc.perform(post("/api/dozenten").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titel":"Dr.","vorname":"Anna"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.felder.nachname").exists());
    }

    @Test
    void dozentAendern() throws Exception {
        long id = anlegen("Dr.", "Anna", "Müller");

        mvc.perform(put("/api/dozenten/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"titel":"Prof. Dr.","vorname":"Anna","nachname":"Schmidt"}"""))
                .andExpect(status().isOk());
        mvc.perform(get("/api/dozenten/{id}", id))
                .andExpect(jsonPath("$.nachname").value("Schmidt"))
                .andExpect(jsonPath("$.titel").value("Prof. Dr."));
    }

    @Test
    void unbenutztenDozentLoeschen() throws Exception {
        long id = anlegen("Dr.", "Anna", "Müller");

        mvc.perform(delete("/api/dozenten/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nachname").value("Müller"));
        mvc.perform(get("/api/dozenten/{id}", id)).andExpect(status().isNotFound());
    }

    // Löschschutz bei Verwendung in einem Modul: siehe ModulApiTest

    @Test
    void sucheFuerAuswahlfelder() throws Exception {
        anlegen("Prof. Dr.", "Anna", "Müller");
        anlegen("Dr.", "Bernd", "Schmidt");
        anlegen("", "Carla", "Müllerson");

        mvc.perform(get("/api/dozenten?q=müller&sort=nachname,asc"))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].nachname", contains("Müller", "Müllerson")));
        mvc.perform(get("/api/dozenten?q=bernd"))
                .andExpect(jsonPath("$[*].nachname", contains("Schmidt")));
    }

    @Test
    void mehrereDozentenPerIds() throws Exception {
        long a = anlegen("", "A", "Alpha");
        anlegen("", "B", "Beta");
        long c = anlegen("", "C", "Gamma");

        mvc.perform(get("/api/dozenten?ids={a},{c}", a, c))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$[*].nachname", contains("Alpha", "Gamma")));
    }

    @Test
    void unbekannteIdLiefert404() throws Exception {
        mvc.perform(get("/api/dozenten/999999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/dozenten/999999")).andExpect(status().isNotFound());
    }
}
