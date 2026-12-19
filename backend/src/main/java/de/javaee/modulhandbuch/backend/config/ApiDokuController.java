package de.javaee.modulhandbuch.backend.config;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Liefert die interaktive API-Dokumentation (Scalar) unter {@code /api-docs} aus (NFA-04).
 * Scalar liest die von springdoc erzeugte Beschreibung unter {@code /v3/api-docs}.
 * Abschaltbar über {@code springdoc.api-docs.enabled=false}, z. B. mit dem Profil {@code ohne-api-doku}.
 */
@RestController
@Hidden
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true", matchIfMissing = true)
class ApiDokuController {

    private final Resource seite = new ClassPathResource("scalar/index.html");

    @GetMapping({"/api-docs", "/api-docs/"})
    ResponseEntity<Resource> scalar() {
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(seite);
    }
}
