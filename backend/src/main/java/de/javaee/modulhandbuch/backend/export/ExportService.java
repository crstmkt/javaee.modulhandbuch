package de.javaee.modulhandbuch.backend.export;

import de.javaee.modulhandbuch.backend.fehler.NichtGefundenException;
import de.javaee.modulhandbuch.backend.fehler.NichtImplementiertException;
import de.javaee.modulhandbuch.backend.fehler.UngueltigeEingabeException;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.handbuch.ModulhandbuchRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Erzeugt die Exportdatei eines Handbuchs (FA-06). Auch veröffentlichte Handbücher dürfen exportiert werden. */
@Service
@Transactional(readOnly = true)
public class ExportService {

    private final ModulhandbuchRepository handbuecher;
    private final EntityManager entityManager;

    ExportService(ModulhandbuchRepository handbuecher, EntityManager entityManager) {
        this.handbuecher = handbuecher;
        this.entityManager = entityManager;
    }

    /** Word-Export (.docx). */
    public byte[] exportiere(Long handbuchId) {
        return exportiere(handbuchId, "docx");
    }

    public byte[] exportiere(Long handbuchId, String format) {
        Modulhandbuch handbuch = handbuecher.findById(handbuchId)
                .orElseThrow(() -> NichtGefundenException.fuer("Modulhandbuch", handbuchId));
        HandbuchExporter exporter = exporter(format);
        // Zuordnungen werden über den StudienplanerService gepflegt; Stand der Datenbank lesen
        entityManager.flush();
        entityManager.refresh(handbuch);
        return exporter.exportiere(handbuch);
    }

    private static HandbuchExporter exporter(String format) {
        return switch (format == null ? "docx" : format.toLowerCase()) {
            case "docx" -> new WordHandbuchExporter();
            case "pdf" -> throw new NichtImplementiertException("Der PDF-Export (FA-11) ist nicht umgesetzt.");
            default -> throw new UngueltigeEingabeException(
                    "Unbekanntes Format '" + format + "'. Erlaubt sind docx und pdf.");
        };
    }
}
