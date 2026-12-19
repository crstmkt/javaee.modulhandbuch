package de.javaee.modulhandbuch.backend.zuordnung;

/** Ausgabe (Schema Modulzuordnung). */
public record ModulzuordnungDto(
        Long id, Long handbuchId, Long modulId, int studiensemester, Art art, String studienrichtung, int position) {
}
