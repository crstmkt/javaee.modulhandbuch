package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Je Semester liegen höchstens {@code maxModuleProSemester} Module (FA-10). */
@Component
@Order(3)
public class MaxModuleProSemesterRegel implements Platzierungsregel {

    private final ModulzuordnungRepository zuordnungen;

    public MaxModuleProSemesterRegel(ModulzuordnungRepository zuordnungen) {
        this.zuordnungen = zuordnungen;
    }

    @Override
    public void pruefe(Modulhandbuch handbuch, Platzierung platzierung) {
        long belegt = zuordnungen.countByHandbuchIdAndStudiensemesterAndIdNot(
                handbuch.getId(), platzierung.studiensemester(), platzierung.eigeneId());
        if (belegt >= handbuch.getMaxModuleProSemester()) {
            throw new KonfliktException("In Semester " + platzierung.studiensemester() + " sind höchstens "
                    + handbuch.getMaxModuleProSemester() + " Module erlaubt.");
        }
    }
}
