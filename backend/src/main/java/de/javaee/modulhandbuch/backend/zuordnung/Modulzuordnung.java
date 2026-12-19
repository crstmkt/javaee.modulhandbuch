package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.modul.Modul;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Modul in einem Modulhandbuch mit Studiensemester, Art und optionaler Studienrichtung (FA-04).
 * Verweist auf das Modul, nicht auf eine Kopie (Erweiterungspfad FA-05: später auf eine Modulversion).
 */
@Entity
public class Modulzuordnung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "handbuch_id", nullable = false, updatable = false)
    private Modulhandbuch handbuch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modul_id", nullable = false, updatable = false)
    private Modul modul;

    private int studiensemester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Art art;

    private String studienrichtung;

    /** Reihenfolge der Karten innerhalb eines Semesters, beginnt bei 0. */
    private int position;

    protected Modulzuordnung() {
    }

    public Modulzuordnung(Modulhandbuch handbuch, Modul modul) {
        this.handbuch = handbuch;
        this.modul = modul;
    }

    /** Prototype: neue Zuordnung für ein anderes Handbuch; das Modul wird referenziert, nicht kopiert. */
    public Modulzuordnung kopieFuer(Modulhandbuch zielHandbuch) {
        Modulzuordnung k = new Modulzuordnung(zielHandbuch, modul);
        k.studiensemester = studiensemester;
        k.art = art;
        k.studienrichtung = studienrichtung;
        k.position = position;
        return k;
    }

    public Long getId() { return id; }
    public Modulhandbuch getHandbuch() { return handbuch; }
    public Modul getModul() { return modul; }
    public int getStudiensemester() { return studiensemester; }
    public void setStudiensemester(int studiensemester) { this.studiensemester = studiensemester; }
    public Art getArt() { return art; }
    public void setArt(Art art) { this.art = art; }
    public String getStudienrichtung() { return studienrichtung; }
    public void setStudienrichtung(String studienrichtung) { this.studienrichtung = studienrichtung; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
}
