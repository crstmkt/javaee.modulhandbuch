package de.javaee.modulhandbuch.backend.zuordnung;

import de.javaee.modulhandbuch.backend.fehler.KonfliktException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Ein Modul kommt je Handbuch höchstens einmal vor (FA-04). */
@Component
@Order(2)
public class ModulNurEinmalRegel implements Platzierungsregel {

    private final ModulzuordnungRepository zuordnungen;

    public ModulNurEinmalRegel(ModulzuordnungRepository zuordnungen) {
        this.zuordnungen = zuordnungen;
    }

    @Override
    public void pruefe(Modulhandbuch handbuch, Platzierung platzierung) {
        if (zuordnungen.existsByHandbuchIdAndModulIdAndIdNot(handbuch.getId(), platzierung.modulId(), platzierung.eigeneId())) {
            throw new KonfliktException("Das Modul ist diesem Handbuch bereits zugeordnet.");
        }
    }
}
