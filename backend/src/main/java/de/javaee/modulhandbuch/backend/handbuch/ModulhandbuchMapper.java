package de.javaee.modulhandbuch.backend.handbuch;

import de.javaee.modulhandbuch.backend.fehler.UngueltigeEingabeException;
import de.javaee.modulhandbuch.backend.studiengang.StudiengangRepository;
import org.springframework.stereotype.Component;

@Component
public class ModulhandbuchMapper {

    private final StudiengangRepository studiengaenge;

    ModulhandbuchMapper(StudiengangRepository studiengaenge) {
        this.studiengaenge = studiengaenge;
    }

    public ModulhandbuchDto toDto(Modulhandbuch h) {
        return new ModulhandbuchDto(h.getId(), h.getStatus(), h.getStudiengang().getId(), h.getVersion(),
                h.getPruefungsordnung(), h.getGueltigAb(), h.getAnzahlSemester(), h.getMaxModuleProSemester());
    }

    /** Überträgt die Kopfdaten; ohne Angabe bleibt maxModuleProSemester unverändert (beim Anlegen: 6). */
    public void uebernehme(ModulhandbuchEingabe e, Modulhandbuch h) {
        h.setStudiengang(studiengaenge.findById(e.studiengangId()).orElseThrow(() ->
                new UngueltigeEingabeException("Studiengang mit ID " + e.studiengangId() + " existiert nicht.")));
        h.setVersion(e.version().trim());
        h.setPruefungsordnung(e.pruefungsordnung());
        h.setGueltigAb(e.gueltigAb());
        h.setAnzahlSemester(e.anzahlSemester());
        if (e.maxModuleProSemester() != null) {
            h.setMaxModuleProSemester(e.maxModuleProSemester());
        }
    }
}
