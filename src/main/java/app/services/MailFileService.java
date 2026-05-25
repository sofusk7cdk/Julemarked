package app.services;

import app.entities.Vendor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MailFileService {

    private final Path outputDir;

    public MailFileService(Path outputDir) throws IOException {
        this.outputDir = outputDir;
        Files.createDirectories(outputDir);
    }

    public String writeMailFile(Vendor vendor, String content) throws IOException {
        String safeName = sanitizeFileName(vendor.getName()) + "_" + vendor.getRowNumber();
        Path file = outputDir.resolve(safeName + "_mail.txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file.toAbsolutePath().toString();
    }

    String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9æøåÆØÅ_-]", "_").toLowerCase();
    }
}
