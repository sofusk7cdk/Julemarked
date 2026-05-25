package app.services;

import app.entities.Vendor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MailTemplate {

    private final String templateText;

    public MailTemplate(String templateText) {
        this.templateText = templateText;
    }

    public static MailTemplate fromFile(String path) throws IOException {
        String text = Files.readString(Path.of(path), StandardCharsets.UTF_8);
        return new MailTemplate(text);
    }

    public String render(Vendor vendor) {
        return templateText
                .replace("{{navn}}", vendor.getName() != null ? vendor.getName() : "")
                .replace("{{email}}", vendor.getEmail() != null ? vendor.getEmail() : "")
                .replace("{{website}}", vendor.getWebsiteUrl() != null ? vendor.getWebsiteUrl() : "");
    }
}
