package de.javaee.modulhandbuch.backend.export;

import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.modul.Modul;
import de.javaee.modulhandbuch.backend.zuordnung.Modulzuordnung;
import java.util.Comparator;

/**
 * Template Method (FA-06): {@link #exportiere} legt den Ablauf fest, die Unterklassen liefern die Ausgabe
 * je Format. Ein Exporter ist zustandsbehaftet und wird je Export neu erzeugt.
 */
public abstract class HandbuchExporter {

    /** Titelseite, Studienverlaufsplan, Modulblätter nach Semester, Abschluss. */
    public final byte[] exportiere(Modulhandbuch handbuch) {
        titelseite(handbuch);
        verlaufsplan(handbuch);
        handbuch.getZuordnungen().stream()
                .sorted(Comparator.comparingInt(Modulzuordnung::getStudiensemester)
                        .thenComparingInt(Modulzuordnung::getPosition)
                        .thenComparing(Modulzuordnung::getId))
                .map(Modulzuordnung::getModul)
                .forEach(this::modulblatt);
        return abschliessen();
    }

    protected abstract void titelseite(Modulhandbuch handbuch);

    protected abstract void verlaufsplan(Modulhandbuch handbuch);

    protected abstract void modulblatt(Modul modul);

    protected abstract byte[] abschliessen();
}
