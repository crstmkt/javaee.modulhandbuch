package de.javaee.modulhandbuch.backend.handbuch;

import java.time.LocalDate;

/** Ausgabe (Schema Modulhandbuch). */
public record ModulhandbuchDto(
        Long id,
        Status status,
        Long studiengangId,
        String version,
        String pruefungsordnung,
        LocalDate gueltigAb,
        int anzahlSemester,
        int maxModuleProSemester) {
}
