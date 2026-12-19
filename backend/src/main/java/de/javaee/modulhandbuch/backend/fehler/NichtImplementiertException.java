package de.javaee.modulhandbuch.backend.fehler;

/** Im Vertrag beschriebene, aber noch nicht umgesetzte Funktion (501). */
public class NichtImplementiertException extends RuntimeException {

    public NichtImplementiertException(String meldung) {
        super(meldung);
    }
}
