package de.javaee.modulhandbuch.backend.api;

import de.javaee.modulhandbuch.backend.fehler.UngueltigeEingabeException;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Gemeinsame Listenparameter aller Ressourcen (openapi.yaml: Page, Size, Sort, Ids).
 *
 * @param page Seitennummer ab 0
 * @param size Seitengröße 1 bis 200, Standard 25
 * @param sort {@code feld,asc} oder {@code feld,desc}
 * @param ids  lädt mehrere Objekte in einem Aufruf (getMany)
 */
public record Listenabfrage(
        @Parameter(description = "Seitennummer, beginnt bei 0") Integer page,
        @Parameter(description = "Seitengröße, 1 bis 200") Integer size,
        @Parameter(description = "Format feld,asc oder feld,desc", example = "titel,asc") String sort,
        @Parameter(description = "Kommagetrennte IDs (getMany)") List<Long> ids) {

    public static final int STANDARD_SIZE = 25;
    public static final int MAX_SIZE = 200;

    public Pageable pageable(Set<String> sortierbareFelder) {
        int p = page == null ? 0 : page;
        int s = size == null ? STANDARD_SIZE : size;
        if (p < 0) {
            throw new UngueltigeEingabeException("page muss mindestens 0 sein.");
        }
        if (s < 1 || s > MAX_SIZE) {
            throw new UngueltigeEingabeException("size muss zwischen 1 und " + MAX_SIZE + " liegen.");
        }
        return PageRequest.of(p, s, sortierung(sortierbareFelder));
    }

    private Sort sortierung(Set<String> sortierbareFelder) {
        if (sort == null || sort.isBlank()) {
            return Sort.by("id");
        }
        String[] teile = sort.split(",");
        String feld = teile[0].trim();
        if (!sortierbareFelder.contains(feld)) {
            throw new UngueltigeEingabeException("Nach '" + feld + "' kann nicht sortiert werden.");
        }
        Sort.Direction richtung = Sort.Direction.ASC;
        if (teile.length > 1) {
            richtung = switch (teile[1].trim().toLowerCase(Locale.ROOT)) {
                case "asc" -> Sort.Direction.ASC;
                case "desc" -> Sort.Direction.DESC;
                default -> throw new UngueltigeEingabeException("Sortierrichtung muss asc oder desc sein.");
            };
        }
        return Sort.by(richtung, feld).and(Sort.by("id"));
    }
}
