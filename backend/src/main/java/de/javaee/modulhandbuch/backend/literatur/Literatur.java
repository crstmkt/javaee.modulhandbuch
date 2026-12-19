package de.javaee.modulhandbuch.backend.literatur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Literatur (FA-09). */
@Entity
public class Literatur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String autoren;

    @Column(nullable = false, length = 1000)
    private String titel;

    private Integer jahr;

    private String auflage;

    private String verlag;

    public Long getId() {
        return id;
    }

    public String getAutoren() {
        return autoren;
    }

    public void setAutoren(String autoren) {
        this.autoren = autoren;
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public Integer getJahr() {
        return jahr;
    }

    public void setJahr(Integer jahr) {
        this.jahr = jahr;
    }

    public String getAuflage() {
        return auflage;
    }

    public void setAuflage(String auflage) {
        this.auflage = auflage;
    }

    public String getVerlag() {
        return verlag;
    }

    public void setVerlag(String verlag) {
        this.verlag = verlag;
    }
}
