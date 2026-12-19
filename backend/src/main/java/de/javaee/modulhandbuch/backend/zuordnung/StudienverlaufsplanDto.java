package de.javaee.modulhandbuch.backend.zuordnung;

import java.util.List;

/** Abgeleitete Ansicht eines Handbuchs, nach Semester gruppiert (Schema Studienverlaufsplan). Wird nicht gespeichert. */
public record StudienverlaufsplanDto(Long handbuchId, List<Semester> semester) {

    public record Semester(int studiensemester, int creditsSumme, List<Eintrag> module) {
    }

    /** {@code notengewicht} = credits / gesamtCredits des Studiengangs. */
    public record Eintrag(Long zuordnungId, Long modulId, String titel, int credits, Art art,
                          String studienrichtung, double notengewicht) {
    }
}
