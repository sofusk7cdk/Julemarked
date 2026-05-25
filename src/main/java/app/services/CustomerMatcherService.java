package app.services;

import app.entities.IncomingMail;
import app.entities.Vendor;

import java.util.List;
import java.util.Optional;

public class CustomerMatcherService {

    public Optional<Vendor> match(IncomingMail mail, List<Vendor> vendors) {
        if (mail.getVendorRowNumber() >= 0) {
            return vendors.stream()
                    .filter(v -> v.getRowNumber() == mail.getVendorRowNumber())
                    .findFirst();
        }
        if (mail.getFromEmail() == null || mail.getFromEmail().isBlank()) {
            return Optional.empty();
        }
        return vendors.stream()
                .filter(v -> v.getEmail() != null && !v.getEmail().isBlank())
                .filter(v -> v.getEmail().equalsIgnoreCase(mail.getFromEmail().trim()))
                .findFirst();
    }
}
