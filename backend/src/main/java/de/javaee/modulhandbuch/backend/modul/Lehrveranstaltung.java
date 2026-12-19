package de.javaee.modulhandbuch.backend.modul;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Lehrveranstaltung eines Moduls: Art, SWS, Gruppengröße. Die Kontaktzeit liegt am Modul. */
@Entity
public class Lehrveranstaltung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String art;

    @Column(nullable = false)
    private double sws;

    private Integer gruppengroesse;

    protected Lehrveranstaltung() {
    }

    public Lehrveranstaltung(String art, double sws, Integer gruppengroesse) {
        this.art = art;
        this.sws = sws;
        this.gruppengroesse = gruppengroesse;
    }

    public Long getId() {
        return id;
    }

    public String getArt() {
        return art;
    }

    public double getSws() {
        return sws;
    }

    public Integer getGruppengroesse() {
        return gruppengroesse;
    }
}
