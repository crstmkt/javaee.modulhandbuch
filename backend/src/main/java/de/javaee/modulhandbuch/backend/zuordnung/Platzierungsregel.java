package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;

/**
 * Regel für das Platzieren eines Moduls in einem Handbuch (Strategy). Alle Regeln sind Spring-Beans und
 * werden vom {@link StudienplanerService} gemeinsam geprüft. Eine verletzte Regel wirft eine
 * {@link de.javaee.modulhandbuch.backend.fehler.KonfliktException} mit Meldung (409).
 */
public interface Platzierungsregel {

    void pruefe(Modulhandbuch handbuch, Platzierung platzierung);
}
