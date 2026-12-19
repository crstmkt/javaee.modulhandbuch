package de.javaee.modulhandbuch.backend.zuordnung;

import org.springframework.stereotype.Component;

@Component
public class ModulzuordnungMapper {

    public ModulzuordnungDto toDto(Modulzuordnung z) {
        return new ModulzuordnungDto(z.getId(), z.getHandbuch().getId(), z.getModul().getId(),
                z.getStudiensemester(), z.getArt(), z.getStudienrichtung(), z.getPosition());
    }
}
