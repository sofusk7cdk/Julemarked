package app.services;

import app.entities.IncomingMail;
import app.entities.Vendor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CustomerMatcherServiceTest {

    private CustomerMatcherService service;
    private List<Vendor> vendors;

    @BeforeEach
    void setUp() {
        service = new CustomerMatcherService();
        vendors = List.of(
                new Vendor(1, "Acme A/S", "desc", "acme.dk", "kontakt@acme.dk"),
                new Vendor(2, "Beta ApS", "desc", "beta.dk", "info@beta.dk"),
                new Vendor(3, "Gamma", "desc", "gamma.dk", null)
        );
    }

    private IncomingMail mail(String fromEmail) {
        return new IncomingMail("<id>", fromEmail, "Re: Hej", "Ja tak", LocalDateTime.now());
    }

    @Test
    void matchPaaEmail() {
        Optional<Vendor> result = service.match(mail("kontakt@acme.dk"), vendors);
        assertTrue(result.isPresent());
        assertEquals("Acme A/S", result.get().getName());
    }

    @Test
    void matchErCaseInsensitiv() {
        Optional<Vendor> result = service.match(mail("KONTAKT@ACME.DK"), vendors);
        assertTrue(result.isPresent());
        assertEquals("Acme A/S", result.get().getName());
    }

    @Test
    void ingenMatchVedUkendtEmail() {
        Optional<Vendor> result = service.match(mail("ukendt@xyz.dk"), vendors);
        assertTrue(result.isEmpty());
    }

    @Test
    void ingenMatchVedNullEmail() {
        Optional<Vendor> result = service.match(mail(null), vendors);
        assertTrue(result.isEmpty());
    }

    @Test
    void vendorMedNullEmailMatchesIkke() {
        // Gamma har null email — må ikke kaste NullPointerException
        Optional<Vendor> result = service.match(mail("gamma@gamma.dk"), vendors);
        assertTrue(result.isEmpty());
    }

    @Test
    void matcherKorrektVendorBlandtFlere() {
        Optional<Vendor> result = service.match(mail("info@beta.dk"), vendors);
        assertTrue(result.isPresent());
        assertEquals("Beta ApS", result.get().getName());
    }
}
