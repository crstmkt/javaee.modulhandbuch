package de.javaee.modulhandbuch.backend.fehler;

/** Verstoß gegen eine Geschäftsregel, z. B. Eindeutigkeit, Löschschutz oder Platzierung (409). */
public class KonfliktException extends RuntimeException {

    public KonfliktException(String meldung) {
        super(meldung);
    }
}
