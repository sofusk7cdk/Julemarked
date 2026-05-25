package app.services;

import app.entities.Vendor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MailTemplateTest {

    private Vendor vendor(String name, String email, String website) {
        return new Vendor(1, name, "desc", website, email);
    }

    @Test
    void render_erstatterNavn() {
        MailTemplate template = new MailTemplate("Kære {{navn}}, velkommen!");
        String result = template.render(vendor("Acme A/S", "test@acme.dk", "acme.dk"));
        assertEquals("Kære Acme A/S, velkommen!", result);
    }

    @Test
    void render_erstatterEmail() {
        MailTemplate template = new MailTemplate("Email: {{email}}");
        String result = template.render(vendor("Acme", "info@acme.dk", "acme.dk"));
        assertEquals("Email: info@acme.dk", result);
    }

    @Test
    void render_erstatterWebsite() {
        MailTemplate template = new MailTemplate("Se {{website}}");
        String result = template.render(vendor("Acme", "a@a.dk", "www.acme.dk"));
        assertEquals("Se www.acme.dk", result);
    }

    @Test
    void render_nullEmailGiverTomStreng() {
        MailTemplate template = new MailTemplate("Email: {{email}}");
        String result = template.render(vendor("Acme", null, "acme.dk"));
        assertEquals("Email: ", result);
    }

    @Test
    void render_nullWebsiteGiverTomStreng() {
        MailTemplate template = new MailTemplate("Web: {{website}}");
        String result = template.render(vendor("Acme", "a@a.dk", null));
        assertEquals("Web: ", result);
    }
}
