package de.javaee.modulhandbuch.backend.fehler;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = FehlerHandlerTest.TestController.class)
@Import({FehlerHandler.class, FehlerHandlerTest.TestController.class})
class FehlerHandlerTest {

    record Eingabe(@NotBlank(message = "darf nicht leer sein") String titel) {}

    @RestController
    static class TestController {
        @PostMapping("/test/ungueltig")
        void ungueltig(@Valid @RequestBody Eingabe eingabe) {}

        @GetMapping("/test/nicht-gefunden")
        void nichtGefunden() { throw NichtGefundenException.fuer("Modul", 42L); }

        @GetMapping("/test/konflikt")
        void konflikt() { throw new KonfliktException("In Semester 3 sind höchstens 6 Module erlaubt."); }

        @GetMapping("/test/nicht-implementiert")
        void nichtImplementiert() { throw new NichtImplementiertException("PDF-Export ist nicht umgesetzt."); }
    }

    @Autowired
    MockMvc mvc;

    @Test
    void status400MitFeldmeldungen() throws Exception {
        mvc.perform(post("/test/ungueltig").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.meldung").isString())
                .andExpect(jsonPath("$.felder.titel").value("darf nicht leer sein"));
    }

    @Test
    void status400BeiUnlesbaremJson() throws Exception {
        mvc.perform(post("/test/ungueltig").contentType(MediaType.APPLICATION_JSON).content("{kaputt"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.meldung").isString());
    }

    @Test
    void status404() throws Exception {
        mvc.perform(get("/test/nicht-gefunden"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.meldung").value("Modul mit ID 42 wurde nicht gefunden."))
                .andExpect(jsonPath("$.felder").doesNotExist());
    }

    @Test
    void status409() throws Exception {
        mvc.perform(get("/test/konflikt"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.meldung").value("In Semester 3 sind höchstens 6 Module erlaubt."));
    }

    @Test
    void status501() throws Exception {
        mvc.perform(get("/test/nicht-implementiert"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.status").value(501))
                .andExpect(jsonPath("$.meldung").value("PDF-Export ist nicht umgesetzt."));
    }
}
