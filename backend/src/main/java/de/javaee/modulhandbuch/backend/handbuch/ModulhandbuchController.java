package de.javaee.modulhandbuch.backend.handbuch;

import de.javaee.modulhandbuch.backend.api.Listen;
import de.javaee.modulhandbuch.backend.api.Listenabfrage;
import de.javaee.modulhandbuch.backend.export.ExportService;
import de.javaee.modulhandbuch.backend.export.WordHandbuchExporter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
@RequestMapping("/api/modulhandbuecher")
@Tag(name = "Modulhandbuecher")
class ModulhandbuchController {

    private final ModulhandbuchService service;
    private final ExportService export;

    ModulhandbuchController(ModulhandbuchService service, ExportService export) {
        this.service = service;
        this.export = export;
    }

    @GetMapping
    @Operation(summary = "Modulhandbücher auflisten (FA-02)")
    ResponseEntity<List<ModulhandbuchDto>> liste(@ParameterObject Listenabfrage abfrage,
                                                 @RequestParam(required = false) Long studiengangId,
                                                 @RequestParam(required = false) Status status) {
        return Listen.antwort(service.liste(abfrage, studiengangId, status));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Modulhandbuch anlegen")
    ModulhandbuchDto lege(@Valid @RequestBody ModulhandbuchEingabe eingabe) {
        return service.lege(eingabe);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Modulhandbuch laden")
    ModulhandbuchDto lade(@PathVariable Long id) {
        return service.lade(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modulhandbuch ändern")
    ModulhandbuchDto aendere(@PathVariable Long id, @Valid @RequestBody ModulhandbuchEingabe eingabe) {
        return service.aendere(id, eingabe);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Modulhandbuch mit allen Zuordnungen löschen")
    ModulhandbuchDto loesche(@PathVariable Long id) {
        return service.loesche(id);
    }

    /** Eingabe für die Kopie: nur die neue Versionsbezeichnung. */
    record KopieEingabe(@NotBlank(message = "Version ist Pflicht.") String version) {
    }

    @PostMapping("/{id}/kopie")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Modulhandbuch kopieren (FA-02)",
            description = "Neues Handbuch mit neuen Zuordnungen; Module werden nur referenziert. Status der Kopie ist ENTWURF.")
    ModulhandbuchDto kopiere(@PathVariable Long id, @Valid @RequestBody KopieEingabe eingabe) {
        return service.kopiere(id, eingabe.version());
    }

    @PostMapping("/{id}/veroeffentlichung")
    @Operation(summary = "Modulhandbuch veröffentlichen",
            description = "Setzt den Status auf VEROEFFENTLICHT, nicht rückgängig. 409, wenn schon veröffentlicht oder ohne Zuordnung.")
    ModulhandbuchDto veroeffentliche(@PathVariable Long id) {
        return service.veroeffentliche(id);
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "Modulhandbuch exportieren (FA-06, FA-11)",
            description = "Titelseite, Studienverlaufsplan, Modulblätter nach Semester. Auch für veröffentlichte Handbücher erlaubt. "
                    + "format=pdf gehört zu FA-11 und liefert 501, solange FA-11 fehlt.")
    ResponseEntity<byte[]> exportiere(@PathVariable Long id,
                                      @Parameter(schema = @Schema(allowableValues = {"docx", "pdf"}, defaultValue = "docx"))
                                      @RequestParam(defaultValue = "docx") String format) {
        byte[] datei = export.exportiere(id, format);
        String dateiname = "modulhandbuch-" + id + ".docx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(WordHandbuchExporter.CONTENT_TYPE))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(dateiname).build().toString())
                .body(datei);
    }
}
