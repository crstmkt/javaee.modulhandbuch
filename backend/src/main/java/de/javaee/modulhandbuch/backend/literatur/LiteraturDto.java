package de.javaee.modulhandbuch.backend.literatur;

/** Ausgabe (Schema Literatur). */
public record LiteraturDto(Long id, String autoren, String titel, Integer jahr, String auflage, String verlag) {
}
