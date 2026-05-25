package app.services;

import app.entities.IncomingMail;
import app.entities.Vendor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Læser simulerede mailsvar fra lokale .txt-filer i stedet for IMAP.
 * Filformat: første linje = svartekst, derefter "---", derefter original mail.
 * Filnavnsmønster: {navn}_{rowNumber}_mail.txt
 */
public class LocalIncomingMailService implements IncomingMailProvider {

    private static final Logger log = LogManager.getLogger(LocalIncomingMailService.class);
    private static final Pattern ROW_NUMBER_PATTERN = Pattern.compile("_(\\d+)_mail\\.txt$");

    private final Path inputDir;
    private final List<Vendor> vendors;

    public LocalIncomingMailService(Path inputDir, List<Vendor> vendors) {
        this.inputDir = inputDir;
        this.vendors = vendors;
    }

    public List<IncomingMail> fetchMails() throws IOException {
        List<IncomingMail> result = new ArrayList<>();

        List<Path> files = Files.list(inputDir)
                .filter(p -> p.toString().endsWith(".txt"))
                .sorted()
                .toList();

        log.info("Fandt {} filer i {}", files.size(), inputDir);

        for (Path file : files) {
            try {
                IncomingMail mail = parseFile(file);
                if (mail != null) result.add(mail);
            } catch (Exception e) {
                log.error("Kunne ikke læse fil {}: {}", file.getFileName(), e.getMessage());
            }
        }

        return result;
    }

    private IncomingMail parseFile(Path file) throws IOException {
        String filename = file.getFileName().toString();
        int rowNumber = extractRowNumber(filename);
        if (rowNumber < 0) {
            log.warn("Kan ikke bestemme rowNumber fra filnavn: {}", filename);
            return null;
        }

        Vendor vendor = findVendorByRow(rowNumber);
        if (vendor == null) {
            log.warn("Ingen vendor fundet for rowNumber {} (fil: {})", rowNumber, filename);
            return null;
        }

        String content = Files.readString(file, StandardCharsets.UTF_8);
        String[] parts = content.split("---\n", 2);

        String replyText = parts[0].trim();
        String originalBody = parts.length > 1 ? parts[1].trim() : "";

        String messageId = "<local:" + filename + ">";
        return new IncomingMail(messageId, vendor.getEmail(), filename, replyText + "\n" + originalBody, LocalDateTime.now(), rowNumber);
    }

    private int extractRowNumber(String filename) {
        Matcher m = ROW_NUMBER_PATTERN.matcher(filename);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    private Vendor findVendorByRow(int rowNumber) {
        return vendors.stream()
                .filter(v -> v.getRowNumber() == rowNumber)
                .findFirst()
                .orElse(null);
    }
}
