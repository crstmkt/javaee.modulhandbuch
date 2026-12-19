package de.javaee.modulhandbuch.backend.dozent;

import jakarta.validation.constraints.NotBlank;

/** Eingabe zum Anlegen und Ändern (Schema DozentEingabe). */
public record DozentEingabe(
        String titel,
        String vorname,
        @NotBlank(message = "Nachname ist Pflicht.") String nachname) {
}
