package de.javaee.modulhandbuch.backend.studiengang;

/** Ausgabe (Schema Studiengang). */
public record StudiengangDto(Long id, String name, String abschluss, int gesamtCredits) {
}
