package app.services;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExcelHeaderService {

    // Alle kolonner i arket — eksisterende + nye
    private static final Map<Integer, String> HEADERS = new LinkedHashMap<>();

    static {
        HEADERS.put(0,  "Navn");
        HEADERS.put(1,  "Beskrivelse");
        HEADERS.put(2,  "Website");
        HEADERS.put(3,  "Email");
        HEADERS.put(4,  "MailStatus");
        HEADERS.put(5,  "MailFil");
        HEADERS.put(6,  "SvarStatus");
        HEADERS.put(7,  "SvarDato");
        HEADERS.put(8,  "SvarFraEmail");
        HEADERS.put(9,  "SvarEmne");
        HEADERS.put(10, "SvarUddrag");
        HEADERS.put(11, "MailMessageId");
    }

    // Kolonnebredder i antal tegn
    private static final Map<Integer, Integer> WIDTHS = new LinkedHashMap<>();

    static {
        WIDTHS.put(0,  25);
        WIDTHS.put(1,  35);
        WIDTHS.put(2,  30);
        WIDTHS.put(3,  30);
        WIDTHS.put(4,  15);
        WIDTHS.put(5,  45);
        WIDTHS.put(6,  12);
        WIDTHS.put(7,  18);
        WIDTHS.put(8,  30);
        WIDTHS.put(9,  30);
        WIDTHS.put(10, 40);
        WIDTHS.put(11, 38);
    }

    public void applyHeaders(Path excelPath) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelPath.toFile());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) headerRow = sheet.createRow(0);

            XSSFCellStyle existingStyle = buildStyle(workbook, new byte[]{(byte) 0xBD, (byte) 0xD7, (byte) 0xEE}); // lys blå
            XSSFCellStyle newStyle     = buildStyle(workbook, new byte[]{(byte) 0xC6, (byte) 0xEF, (byte) 0xCE}); // lys grøn

            for (Map.Entry<Integer, String> entry : HEADERS.entrySet()) {
                int col = entry.getKey();
                String title = entry.getValue();

                Cell cell = headerRow.getCell(col);
                if (cell == null) cell = headerRow.createCell(col);

                cell.setCellValue(title);
                cell.setCellStyle(col <= 3 ? existingStyle : newStyle);
            }

            for (Map.Entry<Integer, Integer> entry : WIDTHS.entrySet()) {
                sheet.setColumnWidth(entry.getKey(), entry.getValue() * 256);
            }

            // Frys øverste række
            sheet.createFreezePane(0, 1);

            try (FileOutputStream fos = new FileOutputStream(excelPath.toFile())) {
                workbook.write(fos);
            }
        }
    }

    private XSSFCellStyle buildStyle(XSSFWorkbook workbook, byte[] rgb) {
        XSSFCellStyle style = workbook.createCellStyle();

        XSSFColor color = new XSSFColor(rgb, null);
        style.setFillForegroundColor(color);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);

        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }
}
