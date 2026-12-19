package de.javaee.modulhandbuch.backend.api;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

/** Listenantwort: JSON-Array mit der Gesamtzahl im Header {@code X-Total-Count}. */
public final class Listen {

    public static final String TOTAL_COUNT = "X-Total-Count";

    private Listen() {
    }

    public static <T> ResponseEntity<List<T>> antwort(Page<T> seite) {
        return ResponseEntity.ok()
                .header(TOTAL_COUNT, String.valueOf(seite.getTotalElements()))
                .body(seite.getContent());
    }
}
