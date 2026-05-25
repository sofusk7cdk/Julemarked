package app.services;

import app.entities.Vendor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VendorService {

    private static final String FILE_PATH = "data/Vendors.xlsx";

    public List<Vendor> loadVendors() throws IOException {
        List<Vendor> vendors = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(FILE_PATH);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            boolean firstRow = true;

            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false; // skip header row
                    continue;
                }
                String name = getCellValue(row, 0);
                String description = getCellValue(row, 1);
                String websiteUrl = getCellValue(row, 2);
                String email = getCellValue(row, 3);

                if (name != null && !name.isBlank()) {
                    vendors.add(new Vendor(row.getRowNum(), name, description, websiteUrl, email));
                }
            }
        }

        return vendors;
    }

    private String getCellValue(Row row, int index) {
        Cell cell = row.getCell(index, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }
}