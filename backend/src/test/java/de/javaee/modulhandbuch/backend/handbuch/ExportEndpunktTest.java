package de.javaee.modulhandbuch.backend.handbuch;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.javaee.modulhandbuch.backend.export.ExportService;
import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.fehler.NichtImplementiertException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** GET /api/modulhandbuecher/{id}/export: Download-Antwort, 404 und 501 (FA-06, FA-11). */
@WebMvcTest(ModulhandbuchController.class)
class ExportEndpunktTest {

    static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ExportService export;

    @MockitoBean
    ModulhandbuchService service;

    @Test
    void docxAlsDownload() throws Exception {
        when(export.exportiere(eq(3L), eq("docx"))).thenReturn(new byte[] {1, 2, 3});

        mvc.perform(get("/api/modulhandbuecher/3/export"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(DOCX))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"modulhandbuch-3.docx\""))
                .andExpect(content().bytes(new byte[] {1, 2, 3}));
        mvc.perform(get("/api/modulhandbuecher/3/export?format=docx")).andExpect(status().isOk());
    }

    @Test
    void unbekanntesHandbuch() throws Exception {
        when(export.exportiere(eq(999L), anyString())).thenThrow(NichtGefundenException.fuer("Modulhandbuch", 999L));

        mvc.perform(get("/api/modulhandbuecher/999/export"))
                .andExpect(status().isNotFound())
                .andExpect(header().doesNotExist("Content-Disposition"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.meldung").isString());
    }

    @Test
    void pdfNochNichtUmgesetzt() throws Exception {
        when(export.exportiere(3L, "pdf")).thenThrow(new NichtImplementiertException("Der PDF-Export (FA-11) ist nicht umgesetzt."));

        mvc.perform(get("/api/modulhandbuecher/3/export?format=pdf"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.status").value(501))
                .andExpect(jsonPath("$.meldung").value("Der PDF-Export (FA-11) ist nicht umgesetzt."));
    }
}
