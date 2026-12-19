package de.javaee.modulhandbuch.backend.dozent;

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
@RequestMapping("/api/dozenten")
@Tag(name = "Dozenten")
class DozentController {

    private final DozentService service;

    DozentController(DozentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Dozenten auflisten (FA-09)")
    ResponseEntity<List<DozentDto>> liste(@ParameterObject Listenabfrage abfrage,
                                         @RequestParam(required = false) String q) {
        return Listen.antwort(service.liste(abfrage, q));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dozent anlegen")
    DozentDto lege(@Valid @RequestBody DozentEingabe eingabe) {
        return service.lege(eingabe);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dozent laden")
    DozentDto lade(@PathVariable Long id) {
        return service.lade(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Dozent ändern")
    DozentDto aendere(@PathVariable Long id, @Valid @RequestBody DozentEingabe eingabe) {
        return service.aendere(id, eingabe);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dozent löschen (nicht, solange ein Modul den Eintrag verwendet)")
    DozentDto loesche(@PathVariable Long id) {
        return service.loesche(id);
    }
}
