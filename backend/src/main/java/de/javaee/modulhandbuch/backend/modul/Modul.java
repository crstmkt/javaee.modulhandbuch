package de.javaee.modulhandbuch.backend.modul;

import de.javaee.modulhandbuch.backend.dozent.Dozent;
import de.javaee.modulhandbuch.backend.literatur.Literatur;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Modul mit den Feldern der Modulhandbuch-Vorlage (FA-03). */
@Entity
public class Modul {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String kennnummer;

    @Column(nullable = false, unique = true)
    private String titel;

    private int credits;

    /** Stunden. */
    private int workload;

    /** Stunden, am Modul und nicht je Lehrveranstaltung. */
    private int kontaktzeit;

    private int dauerSemester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Haeufigkeit haeufigkeit;

    @Column(columnDefinition = "TEXT")
    private String lernergebnisse;
    @Column(columnDefinition = "TEXT")
    private String inhalte;
    @Column(columnDefinition = "TEXT")
    private String lehrUndLernformen;
    @Column(columnDefinition = "TEXT")
    private String formaleVoraussetzungen;
    @Column(columnDefinition = "TEXT")
    private String inhaltlicheVoraussetzungen;
    @Column(columnDefinition = "TEXT")
    private String pruefungsform;
    @Column(columnDefinition = "TEXT")
    private String pruefungsvorleistung;
    @Column(columnDefinition = "TEXT")
    private String vergabeVoraussetzungen;
    @Column(columnDefinition = "TEXT")
    private String verwendung;
    @Column(columnDefinition = "TEXT")
    private String sonstiges;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "modul_id", nullable = false)
    @OrderBy("id")
    private List<Lehrveranstaltung> lehrveranstaltungen = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    private Dozent modulbeauftragter;

    @ManyToMany
    @JoinTable(name = "modul_lehrende",
            joinColumns = @JoinColumn(name = "modul_id"), inverseJoinColumns = @JoinColumn(name = "dozent_id"))
    private Set<Dozent> lehrende = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "modul_literatur",
            joinColumns = @JoinColumn(name = "modul_id"), inverseJoinColumns = @JoinColumn(name = "literatur_id"))
    private Set<Literatur> literatur = new LinkedHashSet<>();

    /** Abgeleitet, nicht gespeichert (NFA-02). */
    public int selbststudium() {
        return workload - kontaktzeit;
    }

    public Long getId() { return id; }
    public String getKennnummer() { return kennnummer; }
    public void setKennnummer(String kennnummer) { this.kennnummer = kennnummer; }
    public String getTitel() { return titel; }
    public void setTitel(String titel) { this.titel = titel; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public int getWorkload() { return workload; }
    public void setWorkload(int workload) { this.workload = workload; }
    public int getKontaktzeit() { return kontaktzeit; }
    public void setKontaktzeit(int kontaktzeit) { this.kontaktzeit = kontaktzeit; }
    public int getDauerSemester() { return dauerSemester; }
    public void setDauerSemester(int dauerSemester) { this.dauerSemester = dauerSemester; }
    public Haeufigkeit getHaeufigkeit() { return haeufigkeit; }
    public void setHaeufigkeit(Haeufigkeit haeufigkeit) { this.haeufigkeit = haeufigkeit; }
    public String getLernergebnisse() { return lernergebnisse; }
    public void setLernergebnisse(String v) { this.lernergebnisse = v; }
    public String getInhalte() { return inhalte; }
    public void setInhalte(String v) { this.inhalte = v; }
    public String getLehrUndLernformen() { return lehrUndLernformen; }
    public void setLehrUndLernformen(String v) { this.lehrUndLernformen = v; }
    public String getFormaleVoraussetzungen() { return formaleVoraussetzungen; }
    public void setFormaleVoraussetzungen(String v) { this.formaleVoraussetzungen = v; }
    public String getInhaltlicheVoraussetzungen() { return inhaltlicheVoraussetzungen; }
    public void setInhaltlicheVoraussetzungen(String v) { this.inhaltlicheVoraussetzungen = v; }
    public String getPruefungsform() { return pruefungsform; }
    public void setPruefungsform(String v) { this.pruefungsform = v; }
    public String getPruefungsvorleistung() { return pruefungsvorleistung; }
    public void setPruefungsvorleistung(String v) { this.pruefungsvorleistung = v; }
    public String getVergabeVoraussetzungen() { return vergabeVoraussetzungen; }
    public void setVergabeVoraussetzungen(String v) { this.vergabeVoraussetzungen = v; }
    public String getVerwendung() { return verwendung; }
    public void setVerwendung(String v) { this.verwendung = v; }
    public String getSonstiges() { return sonstiges; }
    public void setSonstiges(String v) { this.sonstiges = v; }
    public List<Lehrveranstaltung> getLehrveranstaltungen() { return lehrveranstaltungen; }
    public Dozent getModulbeauftragter() { return modulbeauftragter; }
    public void setModulbeauftragter(Dozent modulbeauftragter) { this.modulbeauftragter = modulbeauftragter; }
    public Set<Dozent> getLehrende() { return lehrende; }
    public Set<Literatur> getLiteratur() { return literatur; }

    /** Ersetzt alle Lehrveranstaltungen (sie werden zusammen mit dem Modul gespeichert). */
    public void ersetzeLehrveranstaltungen(List<Lehrveranstaltung> neue) {
        lehrveranstaltungen.clear();
        lehrveranstaltungen.addAll(neue);
    }
}
