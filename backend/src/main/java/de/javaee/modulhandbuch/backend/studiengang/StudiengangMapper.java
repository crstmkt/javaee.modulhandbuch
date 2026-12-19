package de.javaee.modulhandbuch.backend.studiengang;

import org.springframework.stereotype.Component;

@Component
public class StudiengangMapper {

    public StudiengangDto toDto(Studiengang s) {
        return new StudiengangDto(s.getId(), s.getName(), s.getAbschluss(), s.getGesamtCredits());
    }

    public Studiengang toEntity(StudiengangEingabe e) {
        return new Studiengang(e.name(), e.abschluss(), e.gesamtCredits());
    }

    public void uebernehme(StudiengangEingabe e, Studiengang s) {
        s.setName(e.name());
        s.setAbschluss(e.abschluss());
        s.setGesamtCredits(e.gesamtCredits());
    }
}
