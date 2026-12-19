package de.javaee.modulhandbuch.backend.modul;

import java.util.List;

/** Ausgabe (Schema Modul). {@code selbststudium} ist berechnet; ein Notengewicht gibt es nur im Verlaufsplan. */
public record ModulDto(
        Long id,
        String kennnummer,
        String titel,
        int credits,
        int workload,
        int kontaktzeit,
        int selbststudium,
        int dauerSemester,
        Haeufigkeit haeufigkeit,
        String lernergebnisse,
        String inhalte,
        String lehrUndLernformen,
        String formaleVoraussetzungen,
        String inhaltlicheVoraussetzungen,
        String pruefungsform,
        String pruefungsvorleistung,
        String vergabeVoraussetzungen,
        String verwendung,
        String sonstiges,
        List<LehrveranstaltungDto> lehrveranstaltungen,
        Long modulbeauftragterId,
        List<Long> lehrendeIds,
        List<Long> literaturIds) {
}
