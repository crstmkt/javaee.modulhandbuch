package de.javaee.modulhandbuch.backend.dozent;

import org.springframework.stereotype.Component;

@Component
public class DozentMapper {

    public DozentDto toDto(Dozent e) {
        return new DozentDto(e.getId(), e.getTitel(), e.getVorname(), e.getNachname());
    }

    public void uebernehme(DozentEingabe eingabe, Dozent e) {
        e.setTitel(eingabe.titel());
        e.setVorname(eingabe.vorname());
        e.setNachname(eingabe.nachname());
    }
}
