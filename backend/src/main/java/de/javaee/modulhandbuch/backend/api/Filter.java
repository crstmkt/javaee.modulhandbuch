package de.javaee.modulhandbuch.backend.api;

import jakarta.persistence.criteria.Predicate;
import java.util.Collection;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Wiederverwendbare Filter für Listenabfragen. */
public final class Filter {

    private Filter() {
    }

    /** Keine Einschränkung. */
    public static <T> Specification<T> alle() {
        return (root, query, cb) -> cb.conjunction();
    }

    /** Nur Objekte mit den angegebenen IDs (getMany); ohne IDs keine Einschränkung. */
    public static <T> Specification<T> ids(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return alle();
        }
        return (root, query, cb) -> root.get("id").in(ids);
    }

    /** Gleichheit auf einem Attribut; ohne Wert keine Einschränkung. */
    public static <T> Specification<T> gleich(String attribut, Object wert) {
        if (wert == null) {
            return alle();
        }
        return (root, query, cb) -> cb.equal(root.get(attribut), wert);
    }

    /** Freitextsuche (enthält, ohne Groß-/Kleinschreibung) über die angegebenen Textattribute. */
    public static <T> Specification<T> text(String q, String... attribute) {
        if (q == null || q.isBlank()) {
            return alle();
        }
        String muster = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> {
            Predicate[] treffer = new Predicate[attribute.length];
            for (int i = 0; i < attribute.length; i++) {
                treffer[i] = cb.like(cb.lower(root.get(attribute[i])), muster);
            }
            return cb.or(treffer);
        };
    }
}
