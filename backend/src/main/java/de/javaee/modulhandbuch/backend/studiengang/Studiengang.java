package de.javaee.modulhandbuch.backend.studiengang;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Studiengang, z. B. "Angewandte Informatik, Bachelor of Science" (FA-01). */
@Entity
public class Studiengang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String abschluss;

    @Column(nullable = false)
    private int gesamtCredits;

    protected Studiengang() {
    }

    public Studiengang(String name, String abschluss, int gesamtCredits) {
        this.name = name;
        this.abschluss = abschluss;
        this.gesamtCredits = gesamtCredits;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAbschluss() {
        return abschluss;
    }

    public void setAbschluss(String abschluss) {
        this.abschluss = abschluss;
    }

    public int getGesamtCredits() {
        return gesamtCredits;
    }

    public void setGesamtCredits(int gesamtCredits) {
        this.gesamtCredits = gesamtCredits;
    }
}
