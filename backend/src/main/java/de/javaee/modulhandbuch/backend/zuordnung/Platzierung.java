package de.javaee.modulhandbuch.backend.zuordnung;

/**
 * Geplante Lage eines Moduls in einem Handbuch, die die Platzierungsregeln prüfen.
 *
 * @param zuordnungId vorhandene Zuordnung beim Verschieben, {@code null} beim Neuanlegen
 */
public record Platzierung(Long zuordnungId, Long modulId, int studiensemester) {

    /** Platzhalter für "keine eigene Zuordnung", damit Abfragen mit {@code idNot} auch beim Neuanlegen funktionieren. */
    public static final Long KEINE_ID = -1L;

    /** ID der eigenen Zuordnung, die bei Zählungen nicht mitzählt. */
    public Long eigeneId() {
        return zuordnungId == null ? KEINE_ID : zuordnungId;
    }
}
