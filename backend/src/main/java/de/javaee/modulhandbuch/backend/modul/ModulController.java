package de.javaee.modulhandbuch.backend.modul;

import de.javaee.modulhandbuch.backend.api.Listen;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/module")
@Tag(name = "Module")
class ModulController {

    private final ModulService service;

    ModulController(ModulService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Module auflisten (FA-03)")
    ResponseEntity<List<ModulDto>> liste(@ParameterObject Listenabfrage abfrage,
                                         @RequestParam(required = false) String q,
                                         @Parameter(description = "Nur Module, die in diesem Handbuch noch nicht zugeordnet sind (FA-10)")
                                         @RequestParam(required = false) Long nichtInHandbuch) {
        return Listen.antwort(service.liste(abfrage, q, nichtInHandbuch));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Modul anlegen")
    ModulDto lege(@Valid @RequestBody ModulEingabe eingabe) {
        return service.lege(eingabe);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Modul laden")
    ModulDto lade(@PathVariable Long id) {
        return service.lade(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modul ändern", description = "Die Lehrveranstaltungen werden mit dem Modul zusammen ersetzt.")
    ModulDto aendere(@PathVariable Long id, @Valid @RequestBody ModulEingabe eingabe) {
        return service.aendere(id, eingabe);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Modul löschen (nicht, solange es einem Handbuch zugeordnet ist)")
    ModulDto loesche(@PathVariable Long id) {
        return service.loesche(id);
    }
}
