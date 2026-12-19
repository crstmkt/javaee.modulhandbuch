package de.javaee.modulhandbuch.backend.fehler;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/** Einheitliches Fehlerschema der API (Schema {@code Fehler} in openapi.yaml). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Fehler(int status, String meldung, Map<String, String> felder) {

    public Fehler(int status, String meldung) {
        this(status, meldung, null);
    }
}
