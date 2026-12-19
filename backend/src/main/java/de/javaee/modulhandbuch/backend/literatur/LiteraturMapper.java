package de.javaee.modulhandbuch.backend.literatur;

import org.springframework.stereotype.Component;

@Component
public class LiteraturMapper {

    public LiteraturDto toDto(Literatur e) {
        return new LiteraturDto(e.getId(), e.getAutoren(), e.getTitel(), e.getJahr(), e.getAuflage(), e.getVerlag());
    }

    public void uebernehme(LiteraturEingabe eingabe, Literatur e) {
        e.setAutoren(eingabe.autoren());
        e.setTitel(eingabe.titel());
        e.setJahr(eingabe.jahr());
        e.setAuflage(eingabe.auflage());
        e.setVerlag(eingabe.verlag());
    }
}
