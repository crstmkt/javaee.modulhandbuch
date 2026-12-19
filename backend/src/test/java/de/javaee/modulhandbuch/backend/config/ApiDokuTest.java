package de.javaee.modulhandbuch.backend.config;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

class ApiDokuTest {

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class Standard {

        @Autowired
        MockMvc mvc;

        @Test
        void openApiBeschreibungIstErreichbar() throws Exception {
            mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("\"openapi\"")));
        }

        @Test
        void scalarSeiteZeigtAufApiDocs() throws Exception {
            mvc.perform(get("/api-docs")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("data-url=\"/v3/api-docs\"")))
                    .andExpect(content().string(containsString("@scalar/api-reference")));
        }

        @Test
        void swaggerUiIstAbgeschaltet() throws Exception {
            mvc.perform(get("/swagger-ui.html")).andExpect(status().isNotFound());
            mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isNotFound());
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("ohne-api-doku")
    class OhneApiDoku {

        @Autowired
        MockMvc mvc;

        @Test
        void dokumentationIstAbgeschaltet() throws Exception {
            mvc.perform(get("/api-docs")).andExpect(status().isNotFound());
            mvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound());
        }
    }
}
