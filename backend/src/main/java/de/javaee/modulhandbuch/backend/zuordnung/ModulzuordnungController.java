package de.javaee.modulhandbuch.backend.zuordnung;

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

/** Endpunkte des Studienplaners; die Logik liegt im {@link StudienplanerService} (Facade). */
@RestController
@RequestMapping("/api")
@Tag(name = "Modulzuordnungen")
class ModulzuordnungController {

    private final StudienplanerService planer;

    ModulzuordnungController(StudienplanerService planer) {
        this.planer = planer;
    }

    @GetMapping("/modulzuordnungen")
    @Operation(summary = "Zuordnungen auflisten (FA-04, FA-10)")
    ResponseEntity<List<ModulzuordnungDto>> liste(@ParameterObject Listenabfrage abfrage,
                                                  @RequestParam(required = false) Long handbuchId) {
        return Listen.antwort(planer.liste(abfrage, handbuchId));
    }

    @PostMapping("/modulzuordnungen")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Modul in ein Semester ziehen",
            description = "Alle Platzierungsregeln werden geprüft. Eine verletzte Regel führt zu 409 mit Meldung.")
    ModulzuordnungDto platziere(@Valid @RequestBody ModulzuordnungEingabe eingabe) {
        return planer.platziere(eingabe);
    }

    @GetMapping("/modulzuordnungen/{id}")
    @Operation(summary = "Zuordnung laden")
    ModulzuordnungDto lade(@PathVariable Long id) {
        return planer.lade(id);
    }

    @PutMapping("/modulzuordnungen/{id}")
    @Operation(summary = "Zuordnung verschieben oder ändern")
    ModulzuordnungDto verschiebe(@PathVariable Long id, @Valid @RequestBody ModulzuordnungEingabe eingabe) {
        return planer.verschiebe(id, eingabe);
    }

    @DeleteMapping("/modulzuordnungen/{id}")
    @Operation(summary = "Zuordnung entfernen (Modul zurück in die Liste ziehen)")
    ModulzuordnungDto entferne(@PathVariable Long id) {
        return planer.entferne(id);
    }

    @GetMapping("/modulhandbuecher/{id}/studienverlaufsplan")
    @Tag(name = "Modulhandbuecher")
    @Operation(summary = "Studienverlaufsplan lesen (FA-06, FA-10)",
            description = "Abgeleitete Ansicht, nach Semester gruppiert. Wird nicht gespeichert.")
    StudienverlaufsplanDto verlaufsplan(@PathVariable Long id) {
        return planer.verlaufsplan(id);
    }
}
