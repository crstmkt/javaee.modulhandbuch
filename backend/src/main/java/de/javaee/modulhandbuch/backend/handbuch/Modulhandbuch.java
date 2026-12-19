package de.javaee.modulhandbuch.backend.handbuch;

import de.javaee.modulhandbuch.backend.studiengang.Studiengang;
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
import de.javaee.modulhandbuch.backend.zuordnung.Modulzuordnung;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Modulhandbuch: eine Version für genau einen Studiengang (FA-02). */
@Entity
public class Modulhandbuch {

    public static final int STANDARD_MAX_MODULE_PRO_SEMESTER = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "studiengang_id", nullable = false)
    private Studiengang studiengang;

    @Column(nullable = false)
    private String version;

    private String pruefungsordnung;

    private LocalDate gueltigAb;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ENTWURF;

    private int anzahlSemester;

    private int maxModuleProSemester = STANDARD_MAX_MODULE_PRO_SEMESTER;

    /** Modulhandbuch enthält Modulzuordnungen; angelegt und entfernt werden sie über den StudienplanerService. */
    @OneToMany(mappedBy = "handbuch")
    @OrderBy("studiensemester, position, id")
    private List<Modulzuordnung> zuordnungen = new ArrayList<>();

    /** Prototype: neue Instanz mit denselben Kopfdaten, neuer Version und Status ENTWURF. */
    public Modulhandbuch kopie(String neueVersion) {
        Modulhandbuch k = new Modulhandbuch();
        k.studiengang = studiengang;
        k.version = neueVersion;
        k.pruefungsordnung = pruefungsordnung;
        k.gueltigAb = gueltigAb;
        k.anzahlSemester = anzahlSemester;
        k.maxModuleProSemester = maxModuleProSemester;
        return k;
    }

    public boolean istVeroeffentlicht() {
        return status == Status.VEROEFFENTLICHT;
    }

    public List<Modulzuordnung> getZuordnungen() { return Collections.unmodifiableList(zuordnungen); }
    public Long getId() { return id; }
    public Studiengang getStudiengang() { return studiengang; }
    public void setStudiengang(Studiengang studiengang) { this.studiengang = studiengang; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getPruefungsordnung() { return pruefungsordnung; }
    public void setPruefungsordnung(String pruefungsordnung) { this.pruefungsordnung = pruefungsordnung; }
    public LocalDate getGueltigAb() { return gueltigAb; }
    public void setGueltigAb(LocalDate gueltigAb) { this.gueltigAb = gueltigAb; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getAnzahlSemester() { return anzahlSemester; }
    public void setAnzahlSemester(int anzahlSemester) { this.anzahlSemester = anzahlSemester; }
    public int getMaxModuleProSemester() { return maxModuleProSemester; }
    public void setMaxModuleProSemester(int maxModuleProSemester) { this.maxModuleProSemester = maxModuleProSemester; }
}
