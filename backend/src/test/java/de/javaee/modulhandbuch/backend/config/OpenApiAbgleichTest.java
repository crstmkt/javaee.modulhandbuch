package de.javaee.modulhandbuch.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.yaml.snakeyaml.Yaml;

/**
 * Vertrag (FA-08): Pfade und Methoden aus {@code /v3/api-docs} stimmen mit {@code docs/openapi.yaml} überein.
 * Die Pfade in docs/openapi.yaml sind relativ zu {@code servers[0].url} (/api).
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiAbgleichTest {

    private static final Set<String> METHODEN = Set.of("get", "put", "post", "delete", "patch", "head", "options");

    @Autowired
    MockMvc mvc;

    @SuppressWarnings("unchecked")
    static Set<String> operationen(Map<String, Object> dokument, String praefix) {
        Set<String> ops = new TreeSet<>();
        ((Map<String, Map<String, Object>>) dokument.get("paths")).forEach((pfad, eintrag) -> eintrag.keySet().stream()
                .filter(METHODEN::contains)
                .forEach(m -> ops.add(m.toUpperCase() + " " + praefix + pfad)));
        return ops;
    }

    @Test
    @SuppressWarnings("unchecked")
    void pfadeUndMethodenStimmenUeberein() throws Exception {
        Map<String, Object> vertrag = new Yaml().load(Files.readString(Path.of("..", "docs", "openapi.yaml")));
        String praefix = (String) ((java.util.List<Map<String, Object>>) vertrag.get("servers")).get(0).get("url");

        Map<String, Object> laufzeit = new Yaml().load(
                mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString());

        Set<String> erwartet = operationen(vertrag, praefix);
        Set<String> tatsaechlich = operationen(laufzeit, "");
        assertThat(erwartet).isNotEmpty();
        assertThat(tatsaechlich)
                .as("Operationen aus /v3/api-docs gegen docs/openapi.yaml")
                .containsExactlyInAnyOrderElementsOf(erwartet);
    }
}
