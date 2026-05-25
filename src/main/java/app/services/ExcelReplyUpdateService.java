package app.services;

import app.entities.IncomingMail;
import app.entities.ReplyStatus;
import app.entities.Vendor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

public class ExcelReplyUpdateService {

    private static final Logger log = LogManager.getLogger(ExcelReplyUpdateService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Kolonner G–L (indeks 6–11)
    private static final int COL_SVAR_STATUS    = 6;
    private static final int COL_SVAR_DATO      = 7;
    private static final int COL_SVAR_FRA_EMAIL = 8;
    private static final int COL_SVAR_EMNE      = 9;
    private static final int COL_SVAR_UDDRAG    = 10;
    private static final int COL_MESSAGE_ID     = 11;

    private static final int MAX_UDDRAG_LENGTH  = 200;

    public void updateReply(Path excelPath, Vendor vendor, IncomingMail mail, ReplyStatus status) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelPath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.getRow(vendor.getRowNumber());
            if (row == null) {
                row = sheet.createRow(vendor.getRowNumber());
            }

            if (alreadyProcessed(row, mail.getMessageId())) {
                log.warn("Mail {} er allerede behandlet for vendor '{}' — springer over",
                        mail.getMessageId(), vendor.getName());
                return;
            }

            if (hasExistingReply(row) && status != ReplyStatus.UKENDT) {
                log.warn("Vendor '{}' har allerede et svar — nyt svar logges i uddrag men status overskrives ikke",
                        vendor.getName());
                appendToUddrag(row, mail);
                try (FileOutputStream fos = new FileOutputStream(excelPath.toFile())) {
                    workbook.write(fos);
                }
                return;
            }

            setCellValue(row, COL_SVAR_STATUS, status.name());
            setCellValue(row, COL_SVAR_DATO, mail.getReceivedAt() != null
                    ? mail.getReceivedAt().format(DATE_FORMAT) : "");
            setCellValue(row, COL_SVAR_FRA_EMAIL, mail.getFromEmail());
            setCellValue(row, COL_SVAR_EMNE, mail.getSubject());
            setCellValue(row, COL_SVAR_UDDRAG, truncate(mail.getBody()));
            setCellValue(row, COL_MESSAGE_ID, mail.getMessageId());

            try (FileOutputStream fos = new FileOutputStream(excelPath.toFile())) {
                workbook.write(fos);
            }
        }
    }

    public boolean isAlreadyProcessed(Path excelPath, String messageId) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelPath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                Cell cell = row.getCell(COL_MESSAGE_ID, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null && messageId.equals(cell.getStringCellValue())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean alreadyProcessed(Row row, String messageId) {
        Cell cell = row.getCell(COL_MESSAGE_ID, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell != null && messageId != null && messageId.equals(cell.getStringCellValue());
    }

    private boolean hasExistingReply(Row row) {
        Cell cell = row.getCell(COL_SVAR_STATUS, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell != null && !cell.getStringCellValue().isBlank();
    }

    private void appendToUddrag(Row row, IncomingMail mail) {
        Cell cell = row.getCell(COL_SVAR_UDDRAG, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        String existing = (cell != null) ? cell.getStringCellValue() : "";
        String addition = " | Nyt svar " + (mail.getReceivedAt() != null ? mail.getReceivedAt().format(DATE_FORMAT) : "")
                + ": " + truncate(mail.getBody());
        setCellValue(row, COL_SVAR_UDDRAG, existing + addition);
    }

    private void setCellValue(Row row, int colIndex, String value) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private String truncate(String text) {
        if (text == null) return "";
        String cleaned = text.replaceAll("\\s+", " ").trim();
        return cleaned.length() <= MAX_UDDRAG_LENGTH ? cleaned : cleaned.substring(0, MAX_UDDRAG_LENGTH) + "...";
    }
}
