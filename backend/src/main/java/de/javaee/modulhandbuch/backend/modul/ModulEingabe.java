package de.javaee.modulhandbuch.backend.modul;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Eingabe zum Anlegen und Ändern (Schema ModulEingabe). */
public record ModulEingabe(
        String kennnummer,
        @NotBlank(message = "Titel ist Pflicht.") String titel,
        @NotNull(message = "Credits sind Pflicht.") @Min(value = 0, message = "Credits dürfen nicht negativ sein.") Integer credits,
        @NotNull(message = "Workload ist Pflicht.") @Min(value = 0, message = "Workload darf nicht negativ sein.") Integer workload,
        @NotNull(message = "Kontaktzeit ist Pflicht.") @Min(value = 0, message = "Kontaktzeit darf nicht negativ sein.") Integer kontaktzeit,
        @NotNull(message = "Dauer ist Pflicht.") @Min(value = 1, message = "Dauer muss mindestens 1 Semester sein.") Integer dauerSemester,
        @NotNull(message = "Häufigkeit ist Pflicht.") Haeufigkeit haeufigkeit,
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
        List<@Valid LehrveranstaltungEingabe> lehrveranstaltungen,
        Long modulbeauftragterId,
        List<Long> lehrendeIds,
        List<Long> literaturIds) {
}
