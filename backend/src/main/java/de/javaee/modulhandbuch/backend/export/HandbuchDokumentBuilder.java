package de.javaee.modulhandbuch.backend.export;

import de.javaee.modulhandbuch.backend.dozent.Dozent;
import de.javaee.modulhandbuch.backend.handbuch.Modulhandbuch;
import de.javaee.modulhandbuch.backend.literatur.Literatur;
import de.javaee.modulhandbuch.backend.modul.Haeufigkeit;
import de.javaee.modulhandbuch.backend.modul.Lehrveranstaltung;
import de.javaee.modulhandbuch.backend.modul.Modul;
import de.javaee.modulhandbuch.backend.zuordnung.Art;
import de.javaee.modulhandbuch.backend.zuordnung.Modulzuordnung;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGrid;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGridCol;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblLayoutType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;

/** Builder: baut das Word-Dokument eines Modulhandbuchs schrittweise mit Apache POI auf (FA-06). */
public class HandbuchDokumentBuilder {

    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Locale DEUTSCH = Locale.GERMANY;

    /** Auf Windows, macOS und in LibreOffice vorhanden; Calibri fehlt auf dem Mac ohne Office. */
    private static final String SCHRIFT = "Arial";
    private static final int TABELLEN_SCHRIFT = 10;
    /** Satzspiegel A4 mit 2 cm Rand, in Twips (1/20 Punkt). */
    private static final int TEXTBREITE = 11906 - 2 * 1134;
    private static final int[] PLAN_SPALTEN = {1200, 4538, 2900, 1000};
    private static final int[] BLATT_SPALTEN = {2900, TEXTBREITE - 2900};
    private static final String DUNKELBLAU = "1F4E79";
    private static final String HELLBLAU = "DEEAF6";
    private static final String HELLGRAU = "F2F2F2";
    private static final String LINIE = "A6A6A6";

    private final XWPFDocument doc = new XWPFDocument();
    private boolean ersterModulblatt = true;
    /** Der nächste Absatz beginnt auf einer neuen Seite (Absatzeigenschaft statt Umbruchzeichen). */
    private boolean neueSeite = false;

    public HandbuchDokumentBuilder() {
        CTSectPr seite = doc.getDocument().getBody().addNewSectPr();
        CTPageSz format = seite.addNewPgSz();
        format.setW(BigInteger.valueOf(11906));
        format.setH(BigInteger.valueOf(16838));
        CTPageMar rand = seite.addNewPgMar();
        rand.setTop(BigInteger.valueOf(1134));
        rand.setBottom(BigInteger.valueOf(1134));
        rand.setLeft(BigInteger.valueOf(1134));
        rand.setRight(BigInteger.valueOf(1134));
    }

    public HandbuchDokumentBuilder titelseite(Modulhandbuch h) {
        doc.createParagraph().setSpacingBefore(3000);
        absatz("Modulhandbuch", 28, true, ParagraphAlignment.CENTER);
        absatz(h.getStudiengang().getName() + " (" + h.getStudiengang().getAbschluss() + ")", 20, true, ParagraphAlignment.CENTER);
        absatz("Version: " + h.getVersion(), 14, false, ParagraphAlignment.CENTER);
        if (h.getPruefungsordnung() != null) {
            absatz("Prüfungsordnung: " + h.getPruefungsordnung(), 14, false, ParagraphAlignment.CENTER);
        }
        if (h.getGueltigAb() != null) {
            absatz("Gültig ab: " + DATUM.format(h.getGueltigAb()), 14, false, ParagraphAlignment.CENTER);
        }
        seitenumbruch();
        return this;
    }

    /**
     * Tabelle Semester | Modul | Art | Credits. Die Semesterzelle ist über die Module und die Summenzeile
     * des Semesters verbunden; die Kopfzeile wiederholt sich auf jeder Seite.
     */
    public HandbuchDokumentBuilder verlaufsplan(Modulhandbuch h) {
        absatz("Studienverlaufsplan", 18, true, ParagraphAlignment.LEFT);
        Map<Integer, List<Modulzuordnung>> jeSemester = new TreeMap<>();
        for (Modulzuordnung z : h.getZuordnungen().stream()
                .sorted(Comparator.comparingInt(Modulzuordnung::getPosition).thenComparing(Modulzuordnung::getId)).toList()) {
            jeSemester.computeIfAbsent(z.getStudiensemester(), s -> new ArrayList<>()).add(z);
        }
        XWPFTable tabelle = tabelle(PLAN_SPALTEN);
        XWPFTableRow kopf = tabelle.getRow(0);
        kopf.setRepeatHeader(true);
        String[] titel = {"Semester", "Modul", "Art", "Credits"};
        for (int i = 0; i < titel.length; i++) {
            zelle(kopf, i, PLAN_SPALTEN, DUNKELBLAU, i == 3 ? ParagraphAlignment.RIGHT : ParagraphAlignment.LEFT)
                    .createRun().setText(titel[i]);
            formatiere(kopf.getCell(i), true, "FFFFFF");
        }
        for (var e : jeSemester.entrySet()) {
            int summe = 0;
            boolean erste = true;
            for (Modulzuordnung z : e.getValue()) {
                XWPFTableRow zeile = tabelle.createRow();
                semesterZelle(zeile, erste ? String.valueOf(e.getKey()) : null);
                erste = false;
                text(zelle(zeile, 1, PLAN_SPALTEN, null, ParagraphAlignment.LEFT), z.getModul().getTitel(), false);
                XWPFParagraph art = zelle(zeile, 2, PLAN_SPALTEN, null, ParagraphAlignment.LEFT);
                text(art, art(z.getArt()), false);
                if (z.getStudienrichtung() != null) {
                    // Studienrichtung in der zweiten Zeile, kleiner und grau
                    XWPFRun richtung = art.createRun();
                    richtung.addBreak();
                    richtung.setText(z.getStudienrichtung());
                    richtung.setFontFamily(SCHRIFT);
                    richtung.setFontSize(9);
                    richtung.setItalic(true);
                    richtung.setColor("595959");
                }
                text(zelle(zeile, 3, PLAN_SPALTEN, null, ParagraphAlignment.RIGHT), String.valueOf(z.getModul().getCredits()), false);
                summe += z.getModul().getCredits();
            }
            XWPFTableRow summenzeile = tabelle.createRow();
            semesterZelle(summenzeile, erste ? String.valueOf(e.getKey()) : null);
            text(zelle(summenzeile, 1, PLAN_SPALTEN, HELLBLAU, ParagraphAlignment.LEFT), "Summe Semester " + e.getKey(), true);
            text(zelle(summenzeile, 2, PLAN_SPALTEN, HELLBLAU, ParagraphAlignment.LEFT), "", false);
            text(zelle(summenzeile, 3, PLAN_SPALTEN, HELLBLAU, ParagraphAlignment.RIGHT), String.valueOf(summe), true);
        }
        seitenumbruch();
        return this;
    }

    public HandbuchDokumentBuilder modulblatt(Modul m) {
        if (!ersterModulblatt) {
            seitenumbruch();
        }
        ersterModulblatt = false;
        absatz("Modulblatt: " + m.getTitel(), 16, true, ParagraphAlignment.LEFT);
        XWPFTable tabelle = tabelle(BLATT_SPALTEN);
        boolean erste = true;
        for (String[] feld : felder(m)) {
            XWPFTableRow zeile = erste ? tabelle.getRow(0) : tabelle.createRow();
            erste = false;
            text(zelle(zeile, 0, BLATT_SPALTEN, HELLGRAU, ParagraphAlignment.LEFT), feld[0], true);
            text(zelle(zeile, 1, BLATT_SPALTEN, null, ParagraphAlignment.LEFT), feld[1], false);
        }
        return this;
    }

    public byte[] build() {
        try (doc; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<String[]> felder(Modul m) {
        List<String[]> f = new ArrayList<>();
        f.add(new String[] {"Kennnummer", text(m.getKennnummer())});
        f.add(new String[] {"Credits", String.valueOf(m.getCredits())});
        f.add(new String[] {"Workload", m.getWorkload() + " h"});
        f.add(new String[] {"Kontaktzeit", m.getKontaktzeit() + " h"});
        f.add(new String[] {"Selbststudium", m.selbststudium() + " h"});
        f.add(new String[] {"Dauer", m.getDauerSemester() + " Semester"});
        f.add(new String[] {"Häufigkeit", haeufigkeit(m.getHaeufigkeit())});
        f.add(new String[] {"Lehrveranstaltungen", m.getLehrveranstaltungen().stream()
                .map(HandbuchDokumentBuilder::lehrveranstaltung).collect(Collectors.joining("\n"))});
        f.add(new String[] {"Modulbeauftragte(r)", m.getModulbeauftragter() == null ? "" : name(m.getModulbeauftragter())});
        f.add(new String[] {"Lehrende", namen(m.getLehrende())});
        f.add(new String[] {"Lernergebnisse", text(m.getLernergebnisse())});
        f.add(new String[] {"Inhalte", text(m.getInhalte())});
        f.add(new String[] {"Lehr- und Lernformen", text(m.getLehrUndLernformen())});
        f.add(new String[] {"Formale Voraussetzungen", text(m.getFormaleVoraussetzungen())});
        f.add(new String[] {"Inhaltliche Voraussetzungen", text(m.getInhaltlicheVoraussetzungen())});
        f.add(new String[] {"Prüfungsform", text(m.getPruefungsform())});
        f.add(new String[] {"Prüfungsvorleistung", text(m.getPruefungsvorleistung())});
        f.add(new String[] {"Voraussetzungen für die Vergabe von Credits", text(m.getVergabeVoraussetzungen())});
        f.add(new String[] {"Verwendung", text(m.getVerwendung())});
        f.add(new String[] {"Literatur", m.getLiteratur().stream()
                .map(HandbuchDokumentBuilder::literatur).collect(Collectors.joining("\n"))});
        f.add(new String[] {"Sonstiges", text(m.getSonstiges())});
        return f;
    }

    private static String text(String s) {
        return s == null ? "" : s;
    }

    private static String art(Art art) {
        return art == Art.PFLICHT ? "Pflicht" : "Wahlpflicht";
    }

    private static String haeufigkeit(Haeufigkeit h) {
        return switch (h) {
            case WINTERSEMESTER -> "jedes Wintersemester";
            case SOMMERSEMESTER -> "jedes Sommersemester";
            case JEDES_SEMESTER -> "jedes Semester";
        };
    }

    private static String lehrveranstaltung(Lehrveranstaltung lv) {
        String sws = NumberFormat.getNumberInstance(DEUTSCH).format(lv.getSws());
        return lv.getArt() + ", " + sws + " SWS" + (lv.getGruppengroesse() == null ? "" : ", Gruppengröße " + lv.getGruppengroesse());
    }

    private static String name(Dozent d) {
        return Stream.of(d.getTitel(), d.getVorname(), d.getNachname())
                .filter(Objects::nonNull).filter(s -> !s.isBlank()).collect(Collectors.joining(" "));
    }

    private static String namen(Collection<Dozent> dozenten) {
        return dozenten.stream().map(HandbuchDokumentBuilder::name).collect(Collectors.joining(", "));
    }

    /** Autoren: Titel. Auflage, Verlag, Jahr */
    private static String literatur(Literatur l) {
        String details = Stream.of(l.getAuflage(), l.getVerlag(), l.getJahr() == null ? null : l.getJahr().toString())
                .filter(Objects::nonNull).filter(s -> !s.isBlank()).collect(Collectors.joining(", "));
        return l.getAutoren() + ": " + l.getTitel() + (details.isEmpty() ? "" : ". " + details);
    }

    private void absatz(String text, int groesse, boolean fett, ParagraphAlignment ausrichtung) {
        XWPFParagraph p = doc.createParagraph();
        p.setPageBreak(neueSeite);
        neueSeite = false;
        p.setAlignment(ausrichtung);
        p.setSpacingAfter(groesse >= 16 ? 160 : 60);
        XWPFRun r = p.createRun();
        schreibe(r, text);
        r.setFontFamily(SCHRIFT);
        r.setFontSize(groesse);
        r.setBold(fett);
        if (fett) {
            r.setColor(DUNKELBLAU);
        }
    }

    private void seitenumbruch() {
        neueSeite = true;
    }

    /** Tabelle über die Textbreite mit festen Spaltenbreiten, grauen Linien und Innenabstand. */
    private XWPFTable tabelle(int[] spalten) {
        XWPFTable t = doc.createTable();
        t.setWidth(String.valueOf(TEXTBREITE));
        CTTblPr eigenschaften = t.getCTTbl().getTblPr();
        (eigenschaften.isSetTblLayout() ? eigenschaften.getTblLayout() : eigenschaften.addNewTblLayout())
                .setType(STTblLayoutType.FIXED);
        CTTblGrid raster = t.getCTTbl().getTblGrid() == null ? t.getCTTbl().addNewTblGrid() : t.getCTTbl().getTblGrid();
        raster.setGridColArray(new CTTblGridCol[0]);
        for (int breite : spalten) {
            raster.addNewGridCol().setW(BigInteger.valueOf(breite));
        }
        t.setTopBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setBottomBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setLeftBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setRightBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, LINIE);
        t.setCellMargins(50, 100, 50, 100);
        return t;
    }

    /** Zelle i der Zeile mit Breite, Hintergrund und Ausrichtung; liefert ihren (leeren) ersten Absatz. */
    private static XWPFParagraph zelle(XWPFTableRow zeile, int i, int[] spalten, String hintergrund, ParagraphAlignment ausrichtung) {
        zeile.setCantSplitRow(true);
        while (zeile.getTableCells().size() <= i) {
            zeile.addNewTableCell();
        }
        XWPFTableCell c = zeile.getCell(i);
        c.setWidth(String.valueOf(spalten[i]));
        // Innenabstand je Zelle zusätzlich zur Tabelle: manche Programme (TextEdit, Quick Look) lesen nur diesen
        CTTcPr pr = c.getCTTc().isSetTcPr() ? c.getCTTc().getTcPr() : c.getCTTc().addNewTcPr();
        if (!pr.isSetTcMar()) {
            CTTcMar abstand = pr.addNewTcMar();
            abstand.addNewTop().setW(BigInteger.valueOf(50));
            abstand.addNewBottom().setW(BigInteger.valueOf(50));
            abstand.addNewLeft().setW(BigInteger.valueOf(100));
            abstand.addNewRight().setW(BigInteger.valueOf(100));
            for (var seite : List.of(abstand.getTop(), abstand.getBottom(), abstand.getLeft(), abstand.getRight())) {
                seite.setType(STTblWidth.DXA);
            }
        }
        c.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.TOP);
        if (hintergrund != null) {
            c.setColor(hintergrund);
        }
        XWPFParagraph p = c.getParagraphs().isEmpty() ? c.addParagraph() : c.getParagraphs().get(0);
        p.setAlignment(ausrichtung);
        p.setSpacingAfter(0);
        p.setSpacingBefore(0);
        return p;
    }

    /** Semesterspalte: im ersten Eintrag die Nummer (verbunden nach unten), danach Fortsetzung der Verbindung. */
    private static void semesterZelle(XWPFTableRow zeile, String semester) {
        XWPFParagraph p = zelle(zeile, 0, PLAN_SPALTEN, HELLBLAU, ParagraphAlignment.CENTER);
        XWPFTableCell c = zeile.getCell(0);
        CTTcPr pr = c.getCTTc().isSetTcPr() ? c.getCTTc().getTcPr() : c.getCTTc().addNewTcPr();
        pr.addNewVMerge().setVal(semester != null ? STMerge.RESTART : STMerge.CONTINUE);
        if (semester != null) {
            c.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
            XWPFRun r = text(p, semester, true);
            r.setFontSize(14);
            r.setColor(DUNKELBLAU);
        }
    }

    private static void formatiere(XWPFTableCell c, boolean fett, String farbe) {
        for (XWPFRun r : c.getParagraphs().get(0).getRuns()) {
            r.setFontFamily(SCHRIFT);
            r.setFontSize(TABELLEN_SCHRIFT);
            r.setBold(fett);
            r.setColor(farbe);
        }
    }

    private static XWPFRun text(XWPFParagraph p, String text, boolean fett) {
        XWPFRun r = p.createRun();
        schreibe(r, text);
        r.setFontFamily(SCHRIFT);
        r.setFontSize(TABELLEN_SCHRIFT);
        r.setBold(fett);
        return r;
    }

    /** Schreibt den Text in den Run; Zeilenumbrüche im Text werden zu Zeilenumbrüchen in Word. */
    private static void schreibe(XWPFRun r, String text) {
        String[] teile = text.split("\\r?\\n", -1);
        for (int i = 0; i < teile.length; i++) {
            if (i > 0) {
                r.addBreak();
            }
            r.setText(teile[i], i);
        }
    }
}
