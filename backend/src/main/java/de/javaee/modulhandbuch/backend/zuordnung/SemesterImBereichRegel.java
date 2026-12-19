package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Das Studiensemester liegt zwischen 1 und der Anzahl der Semester des Handbuchs (FA-04). */
@Component
@Order(1)
public class SemesterImBereichRegel implements Platzierungsregel {

    @Override
    public void pruefe(Modulhandbuch handbuch, Platzierung platzierung) {
        int semester = platzierung.studiensemester();
        if (semester < 1 || semester > handbuch.getAnzahlSemester()) {
            throw new KonfliktException("Semester " + semester + " liegt außerhalb des Handbuchs (1 bis "
                    + handbuch.getAnzahlSemester() + ").");
        }
    }
}
