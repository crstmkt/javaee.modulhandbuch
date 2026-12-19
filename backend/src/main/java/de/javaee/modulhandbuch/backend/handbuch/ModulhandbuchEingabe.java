package de.javaee.modulhandbuch.backend.handbuch;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Eingabe zum Anlegen und Ändern (Schema ModulhandbuchEingabe). maxModuleProSemester ist beim Anlegen optional (6). */
public record ModulhandbuchEingabe(
        @NotNull(message = "Studiengang ist Pflicht.") Long studiengangId,
        @NotBlank(message = "Version ist Pflicht.") String version,
        String pruefungsordnung,
        LocalDate gueltigAb,
        @NotNull(message = "Anzahl der Semester ist Pflicht.") @Min(value = 1, message = "Anzahl der Semester muss mindestens 1 sein.") Integer anzahlSemester,
        @Min(value = 1, message = "Maximum je Semester muss mindestens 1 sein.") Integer maxModuleProSemester) {
}
