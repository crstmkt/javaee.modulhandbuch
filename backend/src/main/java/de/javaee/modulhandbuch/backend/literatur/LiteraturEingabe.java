package de.javaee.modulhandbuch.backend.literatur;

import jakarta.validation.constraints.NotBlank;

/** Eingabe zum Anlegen und Ändern (Schema LiteraturEingabe). */
public record LiteraturEingabe(
        @NotBlank(message = "Autoren ist Pflicht.") String autoren,
        @NotBlank(message = "Titel ist Pflicht.") String titel,
        Integer jahr,
        String auflage,
        String verlag) {
}
