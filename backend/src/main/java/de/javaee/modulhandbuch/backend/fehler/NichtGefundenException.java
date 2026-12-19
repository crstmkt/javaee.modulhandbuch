package de.javaee.modulhandbuch.backend.fehler;

/** Objekt mit der angegebenen ID existiert nicht (404). */
public class NichtGefundenException extends RuntimeException {

    public NichtGefundenException(String meldung) {
        super(meldung);
    }

    public static NichtGefundenException fuer(String objekt, Long id) {
        return new NichtGefundenException(objekt + " mit ID " + id + " wurde nicht gefunden.");
    }
}
