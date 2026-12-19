package de.javaee.modulhandbuch.backend.export;

import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.modul.Modul;

/** Word-Ausgabe (.docx) des Exportablaufs; baut das Dokument mit dem {@link HandbuchDokumentBuilder}. */
public class WordHandbuchExporter extends HandbuchExporter {

    public static final String CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final HandbuchDokumentBuilder builder = new HandbuchDokumentBuilder();

    @Override
    protected void titelseite(Modulhandbuch handbuch) {
        builder.titelseite(handbuch);
    }

    @Override
    protected void verlaufsplan(Modulhandbuch handbuch) {
        builder.verlaufsplan(handbuch);
    }

    @Override
    protected void modulblatt(Modul modul) {
        builder.modulblatt(modul);
    }

    @Override
    protected byte[] abschliessen() {
        return builder.build();
    }
}
