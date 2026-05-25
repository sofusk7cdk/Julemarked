package app.services;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class ExcelUpdateService {

    private final String filePath;

    public ExcelUpdateService(String filePath) {
        this.filePath = filePath;
    }

    public void updateRow(int rowNumber, String status, String mailFilePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.getRow(rowNumber);
            if (row == null) {
                row = sheet.createRow(rowNumber);
            }

            Cell statusCell = row.getCell(4);
            if (statusCell == null) statusCell = row.createCell(4);
            statusCell.setCellValue(status);

            Cell pathCell = row.getCell(5);
            if (pathCell == null) pathCell = row.createCell(5);
            pathCell.setCellValue(mailFilePath);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }
}
