package de.javaee.modulhandbuch.backend.modul;

import de.javaee.modulhandbuch.backend.dozent.Dozent;
import de.javaee.modulhandbuch.backend.dozent.DozentRepository;
import de.javaee.modulhandbuch.backend.fehler.UngueltigeEingabeException;
import de.javaee.modulhandbuch.backend.literatur.Literatur;
import de.javaee.modulhandbuch.backend.literatur.LiteraturRepository;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Component;

/** Wandelt Modul und DTO um und lädt die referenzierten Dozenten und Literatureinträge. */
@Component
public class ModulMapper {

    private final DozentRepository dozenten;
    private final LiteraturRepository literatur;

    ModulMapper(DozentRepository dozenten, LiteraturRepository literatur) {
        this.dozenten = dozenten;
        this.literatur = literatur;
    }

    public ModulDto toDto(Modul m) {
        return new ModulDto(
                m.getId(), m.getKennnummer(), m.getTitel(), m.getCredits(), m.getWorkload(), m.getKontaktzeit(),
                m.selbststudium(), m.getDauerSemester(), m.getHaeufigkeit(),
                m.getLernergebnisse(), m.getInhalte(), m.getLehrUndLernformen(), m.getFormaleVoraussetzungen(),
                m.getInhaltlicheVoraussetzungen(), m.getPruefungsform(), m.getPruefungsvorleistung(),
                m.getVergabeVoraussetzungen(), m.getVerwendung(), m.getSonstiges(),
                m.getLehrveranstaltungen().stream()
                        .map(l -> new LehrveranstaltungDto(l.getId(), l.getArt(), l.getSws(), l.getGruppengroesse()))
                        .toList(),
                m.getModulbeauftragter() == null ? null : m.getModulbeauftragter().getId(),
                m.getLehrende().stream().map(Dozent::getId).toList(),
                m.getLiteratur().stream().map(Literatur::getId).toList());
    }

    /** Überträgt alle Felder der Eingabe auf das Modul; Lehrveranstaltungen werden ersetzt. */
    public void uebernehme(ModulEingabe e, Modul m) {
        m.setKennnummer(normalisiereKennnummer(e.kennnummer()));
        m.setTitel(e.titel().trim());
        m.setCredits(e.credits());
        m.setWorkload(e.workload());
        m.setKontaktzeit(e.kontaktzeit());
        m.setDauerSemester(e.dauerSemester());
        m.setHaeufigkeit(e.haeufigkeit());
        m.setLernergebnisse(e.lernergebnisse());
        m.setInhalte(e.inhalte());
        m.setLehrUndLernformen(e.lehrUndLernformen());
        m.setFormaleVoraussetzungen(e.formaleVoraussetzungen());
        m.setInhaltlicheVoraussetzungen(e.inhaltlicheVoraussetzungen());
        m.setPruefungsform(e.pruefungsform());
        m.setPruefungsvorleistung(e.pruefungsvorleistung());
        m.setVergabeVoraussetzungen(e.vergabeVoraussetzungen());
        m.setVerwendung(e.verwendung());
        m.setSonstiges(e.sonstiges());
        m.ersetzeLehrveranstaltungen(liste(e.lehrveranstaltungen()).stream()
                .map(l -> new Lehrveranstaltung(l.art(), l.sws(), l.gruppengroesse()))
                .toList());
        m.setModulbeauftragter(e.modulbeauftragterId() == null ? null : dozent(e.modulbeauftragterId()));
        m.getLehrende().clear();
        liste(e.lehrendeIds()).forEach(id -> m.getLehrende().add(dozent(id)));
        m.getLiteratur().clear();
        liste(e.literaturIds()).forEach(id -> m.getLiteratur().add(literatur(id)));
    }

    /** Eine leere Kennnummer zählt als nicht angegeben. */
    static String normalisiereKennnummer(String kennnummer) {
        return kennnummer == null || kennnummer.isBlank() ? null : kennnummer.trim();
    }

    private Dozent dozent(Long id) {
        return dozenten.findById(id)
                .orElseThrow(() -> new UngueltigeEingabeException("Dozent mit ID " + id + " existiert nicht."));
    }

    private Literatur literatur(Long id) {
        return literatur.findById(id)
                .orElseThrow(() -> new UngueltigeEingabeException("Literatur mit ID " + id + " existiert nicht."));
    }

    private static <T> Collection<T> liste(List<T> werte) {
        return werte == null ? List.of() : werte;
    }
}
