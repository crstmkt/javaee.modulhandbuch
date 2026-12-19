package de.javaee.modulhandbuch.backend.zuordnung;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Eingabe zum Anlegen und Ändern einer Zuordnung (Schema ModulzuordnungEingabe). */
public record ModulzuordnungEingabe(
        @NotNull(message = "Handbuch ist Pflicht.") Long handbuchId,
        @NotNull(message = "Modul ist Pflicht.") Long modulId,
        @NotNull(message = "Studiensemester ist Pflicht.") @Min(value = 1, message = "Studiensemester muss mindestens 1 sein.") Integer studiensemester,
        @NotNull(message = "Art ist Pflicht.") Art art,
        String studienrichtung,
        @Min(value = 0, message = "Position darf nicht negativ sein.") Integer position) {
}
