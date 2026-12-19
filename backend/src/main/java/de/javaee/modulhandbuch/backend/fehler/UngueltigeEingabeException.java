package de.javaee.modulhandbuch.backend.fehler;

/** Ungültige Anfrageparameter, z. B. unbekanntes Sortierfeld (400). */
public class UngueltigeEingabeException extends RuntimeException {

    public UngueltigeEingabeException(String meldung) {
        super(meldung);
    }
}
