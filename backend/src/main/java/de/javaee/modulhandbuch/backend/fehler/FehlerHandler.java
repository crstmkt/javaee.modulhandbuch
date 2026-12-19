package de.javaee.modulhandbuch.backend.fehler;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Bildet Ausnahmen auf das Schema {@link Fehler} mit 400, 404, 409 oder 501 ab (FA-08). */
@RestControllerAdvice
public class FehlerHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Fehler> ungueltig(MethodArgumentNotValidException e) {
        Map<String, String> felder = new LinkedHashMap<>();
        for (FieldError f : e.getBindingResult().getFieldErrors()) {
            felder.putIfAbsent(f.getField(), f.getDefaultMessage());
        }
        return antwort(HttpStatus.BAD_REQUEST, "Ungültige Eingabe.", felder);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Fehler> nichtLesbar(Exception e) {
        return antwort(HttpStatus.BAD_REQUEST, "Ungültige Eingabe: Anfrage kann nicht gelesen werden.", null);
    }

    @ExceptionHandler(UngueltigeEingabeException.class)
    ResponseEntity<Fehler> ungueltigeEingabe(UngueltigeEingabeException e) {
        return antwort(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler(NichtGefundenException.class)
    ResponseEntity<Fehler> nichtGefunden(NichtGefundenException e) {
        return antwort(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<Fehler> keineRessource(NoResourceFoundException e) {
        return antwort(HttpStatus.NOT_FOUND, "Pfad nicht gefunden.", null);
    }

    @ExceptionHandler(KonfliktException.class)
    ResponseEntity<Fehler> konflikt(KonfliktException e) {
        return antwort(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    /** Rückfallebene, falls ein Datenbank-Constraint greift, bevor der Service die Regel prüft. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Fehler> constraint(DataIntegrityViolationException e) {
        return antwort(HttpStatus.CONFLICT, "Die Änderung verstößt gegen eine Datenbankregel.", null);
    }

    @ExceptionHandler(NichtImplementiertException.class)
    ResponseEntity<Fehler> nichtImplementiert(NichtImplementiertException e) {
        return antwort(HttpStatus.NOT_IMPLEMENTED, e.getMessage(), null);
    }

    private static ResponseEntity<Fehler> antwort(HttpStatus status, String meldung, Map<String, String> felder) {
        return ResponseEntity.status(status).body(new Fehler(status.value(), meldung, felder));
    }
}
