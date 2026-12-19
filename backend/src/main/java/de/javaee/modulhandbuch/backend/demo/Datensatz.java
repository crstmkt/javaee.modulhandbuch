package de.javaee.modulhandbuch.backend.demo;

import de.javaee.modulhandbuch.backend.modul.Haeufigkeit;
import de.javaee.modulhandbuch.backend.modul.LehrveranstaltungEingabe;
import de.javaee.modulhandbuch.backend.zuordnung.Art;
import java.time.LocalDate;
import java.util.List;

/**
 * Aufbau der Datei {@code demo/angewandte-informatik-fpo2026.json}: ein aus einem echten Modulhandbuch übernommener
 * Datensatz. Reines Einlese-Format für die Demodaten, kein Teil des Fachmodells. Dozenten und Literatur werden über
 * einen Schlüssel referenziert, damit sie nur einmal angelegt werden.
 */
record Datensatz(String quelle, StudiengangDaten studiengang, HandbuchDaten handbuch, List<DozentDaten> dozenten,
                 List<LiteraturDaten> literatur, List<ModulDaten> module) {

    record StudiengangDaten(String name, String abschluss, int gesamtCredits) {
    }

    record HandbuchDaten(String version, String pruefungsordnung, LocalDate gueltigAb, int anzahlSemester,
                         int maxModuleProSemester) {
    }

    record DozentDaten(String schluessel, String titel, String vorname, String nachname) {
    }

    record LiteraturDaten(String schluessel, String autoren, String titel, Integer jahr, String auflage, String verlag) {
    }

    record ModulDaten(String kennnummer, String titel, int credits, int workload, int kontaktzeit, int dauerSemester,
                      Haeufigkeit haeufigkeit, String lernergebnisse, String inhalte, String lehrUndLernformen,
                      String formaleVoraussetzungen, String inhaltlicheVoraussetzungen, String pruefungsform,
                      String pruefungsvorleistung, String vergabeVoraussetzungen, String verwendung, String sonstiges,
                      List<LehrveranstaltungEingabe> lehrveranstaltungen, String modulbeauftragter, List<String> lehrende,
                      List<String> literatur, Platzierung platzierung) {
    }

    record Platzierung(int semester, Art art, String studienrichtung, int position) {
    }
}
