package de.javaee.modulhandbuch.backend.studiengang;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Eingabe zum Anlegen und Ändern (Schema StudiengangEingabe). */
public record StudiengangEingabe(
        @NotBlank(message = "Name ist Pflicht.") String name,
        @NotBlank(message = "Abschluss ist Pflicht.") String abschluss,
        @NotNull(message = "Gesamt-Credits sind Pflicht.") @Min(value = 1, message = "Gesamt-Credits müssen mindestens 1 sein.") Integer gesamtCredits) {
}
