package de.javaee.modulhandbuch.backend.studiengang;

import de.javaee.modulhandbuch.backend.api.Listen;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/studiengaenge")
@Tag(name = "Studiengaenge")
class StudiengangController {

    private final StudiengangService service;

    StudiengangController(StudiengangService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Studiengänge auflisten (FA-01)")
    ResponseEntity<List<StudiengangDto>> liste(@ParameterObject Listenabfrage abfrage,
                                               @RequestParam(required = false) String q) {
        return Listen.antwort(service.liste(abfrage, q));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Studiengang anlegen")
    StudiengangDto lege(@Valid @RequestBody StudiengangEingabe eingabe) {
        return service.lege(eingabe);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Studiengang laden")
    StudiengangDto lade(@PathVariable Long id) {
        return service.lade(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Studiengang ändern")
    StudiengangDto aendere(@PathVariable Long id, @Valid @RequestBody StudiengangEingabe eingabe) {
        return service.aendere(id, eingabe);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Studiengang löschen (nicht, solange Modulhandbücher existieren)")
    StudiengangDto loesche(@PathVariable Long id) {
        return service.loesche(id);
    }
}
