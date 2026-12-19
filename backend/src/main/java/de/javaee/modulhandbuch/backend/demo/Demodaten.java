package de.javaee.modulhandbuch.backend.demo;

import de.javaee.modulhandbuch.backend.dozent.DozentEingabe;
import de.javaee.modulhandbuch.backend.dozent.DozentService;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchEingabe;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchService;
import de.javaee.modulhandbuch.backend.literatur.LiteraturEingabe;
import de.javaee.modulhandbuch.backend.literatur.LiteraturService;
import de.javaee.modulhandbuch.backend.modul.ModulEingabe;
import de.javaee.modulhandbuch.backend.modul.ModulService;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangEingabe;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangRepository;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangService;
import de.javaee.modulhandbuch.backend.zuordnung.ModulzuordnungEingabe;
import de.javaee.modulhandbuch.backend.zuordnung.StudienplanerService;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Demodaten für den Entwicklungsbetrieb mit H2 (10.4): das echte Modulhandbuch des Bachelor-Verbund-Studiengangs
 * Angewandte Informatik (FPO März 2026, Version WS 2026/27) aus {@code demo/angewandte-informatik-fpo2026.json},
 * siehe {@link Datensatz}. Enthält Dozenten, Literatur, alle Modulblätter und den Studienverlaufsplan über neun
 * Semester mit Studienrichtungen (A-05). Läuft nur bei {@code modulhandbuch.demodaten=true} und leerer Datenbank;
 * im Profil postgres und in Tests aus. Angelegt wird über die Services, damit alle Fach- und Platzierungsregeln gelten.
 */
@Component
@ConditionalOnProperty(name = "modulhandbuch.demodaten", havingValue = "true")
class Demodaten implements ApplicationRunner {

    static final String DATENSATZ = "demo/angewandte-informatik-fpo2026.json";

    private static final Logger LOG = LoggerFactory.getLogger(Demodaten.class);

    private final StudiengangRepository studiengangRepository;
    private final StudiengangService studiengaenge;
    private final ModulhandbuchService handbuecher;
    private final DozentService dozenten;
    private final LiteraturService literatur;
    private final ModulService module;
    private final StudienplanerService planer;
    private final JsonMapper json;

    Demodaten(StudiengangRepository studiengangRepository, StudiengangService studiengaenge,
              ModulhandbuchService handbuecher, DozentService dozenten, LiteraturService literatur,
              ModulService module, StudienplanerService planer, JsonMapper json) {
        this.studiengangRepository = studiengangRepository;
        this.studiengaenge = studiengaenge;
        this.handbuecher = handbuecher;
        this.dozenten = dozenten;
        this.literatur = literatur;
        this.module = module;
        this.planer = planer;
        this.json = json;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (studiengangRepository.count() > 0) {
            return;
        }
        Datensatz d = lies();
        long handbuch = lege(d);
        LOG.info("Demodaten angelegt: {} ({}), Modulhandbuch {} (ID {}) mit {} Modulen", d.studiengang().name(),
                d.studiengang().abschluss(), d.handbuch().version(), handbuch, d.module().size());
    }

    private Datensatz lies() {
        try (InputStream in = new ClassPathResource(DATENSATZ).getInputStream()) {
            return json.readValue(in, Datensatz.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Datensatz " + DATENSATZ + " nicht lesbar", e);
        }
    }

    /** Legt Studiengang, Handbuch, Dozenten, Literatur und Module an und platziert sie wie im Studienverlaufsplan. */
    private long lege(Datensatz d) {
        long sg = studiengaenge.lege(new StudiengangEingabe(d.studiengang().name(), d.studiengang().abschluss(),
                d.studiengang().gesamtCredits())).id();
        Datensatz.HandbuchDaten h = d.handbuch();
        long hb = handbuecher.lege(new ModulhandbuchEingabe(sg, h.version(), h.pruefungsordnung(), h.gueltigAb(),
                h.anzahlSemester(), h.maxModuleProSemester())).id();
        Map<String, Long> dozentIds = new HashMap<>();
        d.dozenten().forEach(x -> dozentIds.put(x.schluessel(),
                dozenten.lege(new DozentEingabe(x.titel(), x.vorname(), x.nachname())).id()));
        Map<String, Long> literaturIds = new HashMap<>();
        d.literatur().forEach(x -> literaturIds.put(x.schluessel(),
                literatur.lege(new LiteraturEingabe(x.autoren(), x.titel(), x.jahr(), x.auflage(), x.verlag())).id()));
        for (Datensatz.ModulDaten m : d.module()) {
            long id = module.lege(new ModulEingabe(m.kennnummer(), m.titel(), m.credits(), m.workload(), m.kontaktzeit(),
                    m.dauerSemester(), m.haeufigkeit(), m.lernergebnisse(), m.inhalte(), m.lehrUndLernformen(),
                    m.formaleVoraussetzungen(), m.inhaltlicheVoraussetzungen(), m.pruefungsform(), m.pruefungsvorleistung(),
                    m.vergabeVoraussetzungen(), m.verwendung(), m.sonstiges(), m.lehrveranstaltungen(),
                    m.modulbeauftragter() == null ? null : dozentIds.get(m.modulbeauftragter()),
                    m.lehrende().stream().map(dozentIds::get).toList(),
                    m.literatur().stream().map(literaturIds::get).toList())).id();
            Datensatz.Platzierung p = m.platzierung();
            if (p != null) {
                planer.platziere(new ModulzuordnungEingabe(hb, id, p.semester(), p.art(), p.studienrichtung(), p.position()));
            }
        }
        return hb;
    }
}
