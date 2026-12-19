package de.javaee.modulhandbuch.backend.config;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Auslieferung der Oberfläche: index.html, Fallback für Router-Pfade, /api bleibt unberührt. */
@SpringBootTest
@AutoConfigureMockMvc
class OberflaecheTest {

    @Autowired
    MockMvc mvc;

    @Test
    void startseite() throws Exception {
        // "/" leitet Spring Boot an die Welcome-Page weiter
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
        mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Modulhandbuch-Verwaltung")));
        mvc.perform(get("/gibtesnicht.js")).andExpect(status().isNotFound());
    }

    @Test
    void deepLinkFaelltAufIndexHtmlZurueck() throws Exception {
        mvc.perform(get("/modulhandbuecher/1/planer"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<div id=\"root\">")));
    }

    @Test
    void unbekannterApiPfadBleibt404() throws Exception {
        mvc.perform(get("/api/gibtesnicht"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/studiengaenge")).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void apiDokuBleibtErreichbar() throws Exception {
        mvc.perform(get("/api-docs")).andExpect(status().isOk()).andExpect(content().string(containsString("api-reference")));
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.openapi").exists());
    }
}
