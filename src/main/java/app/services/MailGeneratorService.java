package app.services;

import app.entities.Vendor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class MailGeneratorService {

    private static final Logger log = LogManager.getLogger(MailGeneratorService.class);

    private final MailTemplate template;
    private final MailFileService mailFileService;
    private final ExcelUpdateService excelUpdateService;

    public MailGeneratorService(MailTemplate template, MailFileService mailFileService, ExcelUpdateService excelUpdateService) {
        this.template = template;
        this.mailFileService = mailFileService;
        this.excelUpdateService = excelUpdateService;
    }

    public void generateAll(List<Vendor> vendors) {
        int success = 0;
        int failed = 0;

        for (Vendor vendor : vendors) {
            if (vendor.getName() == null || vendor.getName().isBlank()) {
                log.warn("Springer over række {} – mangler navn", vendor.getRowNumber());
                failed++;
                continue;
            }

            try {
                String content = template.render(vendor);
                String filePath = mailFileService.writeMailFile(vendor, content);
                excelUpdateService.updateRow(vendor.getRowNumber(), "MAIL_OPRETTET", filePath);
                log.info("Mail oprettet for '{}': {}", vendor.getName(), filePath);
                success++;
            } catch (Exception e) {
                log.error("Fejl ved behandling af '{}': {}", vendor.getName(), e.getMessage());
                try {
                    excelUpdateService.updateRow(vendor.getRowNumber(), "FEJL", "");
                } catch (Exception updateEx) {
                    log.error("Kunne ikke opdatere Excel med fejlstatus for række {}: {}", vendor.getRowNumber(), updateEx.getMessage());
                }
                failed++;
            }
        }

        log.info("Færdig: {} mails oprettet, {} fejlet", success, failed);
        System.out.printf("Færdig: %d mails oprettet, %d fejlet%n", success, failed);
    }
}
