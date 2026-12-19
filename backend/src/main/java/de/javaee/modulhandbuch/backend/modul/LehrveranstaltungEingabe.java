package de.javaee.modulhandbuch.backend.modul;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LehrveranstaltungEingabe(
        @NotBlank(message = "Art ist Pflicht.") String art,
        @NotNull(message = "SWS sind Pflicht.") @Min(value = 0, message = "SWS dürfen nicht negativ sein.") Double sws,
        Integer gruppengroesse) {
}
