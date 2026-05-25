package app.services;

import app.entities.Vendor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MailFileServiceTest {

    @TempDir
    Path tempDir;

    private Vendor vendor(int row, String name) {
        return new Vendor(row, name, "", "", "");
    }

    @Test
    void sanitizeFileName_fjernersærligeTegn() throws IOException {
        MailFileService service = new MailFileService(tempDir);
        assertEquals("acme_a_s", service.sanitizeFileName("Acme A/S"));
    }

    @Test
    void sanitizeFileName_bevarerDanskebogstaver() throws IOException {
        MailFileService service = new MailFileService(tempDir);
        assertEquals("blå_ål", service.sanitizeFileName("Blå Ål"));
    }

    @Test
    void writeMailFile_opretterFil() throws IOException {
        MailFileService service = new MailFileService(tempDir);
        Vendor v = vendor(5, "Test Firma");
        String path = service.writeMailFile(v, "Hej verden");
        assertTrue(Files.exists(Path.of(path)));
        assertEquals("Hej verden", Files.readString(Path.of(path)));
    }

    @Test
    void writeMailFile_filnavnIndeholderRowNumber() throws IOException {
        MailFileService service = new MailFileService(tempDir);
        Vendor v = vendor(7, "Firma X");
        String path = service.writeMailFile(v, "test");
        assertTrue(path.contains("_7_"));
    }
}
