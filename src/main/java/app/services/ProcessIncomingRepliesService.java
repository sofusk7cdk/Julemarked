package app.services;

import app.entities.IncomingMail;
import app.entities.ReplyStatus;
import app.entities.Vendor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProcessIncomingRepliesService {

    private static final Logger log = LogManager.getLogger(ProcessIncomingRepliesService.class);

    private final IncomingMailProvider incomingMailService;
    private final VendorService vendorService;
    private final CustomerMatcherService matcherService;
    private final ReplyAnalyser analysisService;
    private final ExcelReplyUpdateService updateService;
    private final Path excelPath;

    public ProcessIncomingRepliesService(
            IncomingMailProvider incomingMailService,
            VendorService vendorService,
            CustomerMatcherService matcherService,
            ReplyAnalyser analysisService,
            ExcelReplyUpdateService updateService,
            Path excelPath) {
        this.incomingMailService = incomingMailService;
        this.vendorService = vendorService;
        this.matcherService = matcherService;
        this.analysisService = analysisService;
        this.updateService = updateService;
        this.excelPath = excelPath;
    }

    public void processReplies() throws Exception {
        List<Vendor> vendors = vendorService.loadVendors();
        List<IncomingMail> mails = incomingMailService.fetchMails();

        log.info("Hentede {} mails", mails.size());

        int matched = 0, ja = 0, nej = 0, ukendt = 0;
        List<String> ingenMatch = new ArrayList<>();

        for (IncomingMail mail : mails) {
            Optional<Vendor> vendorOpt = matcherService.match(mail, vendors);

            if (vendorOpt.isEmpty()) {
                log.warn("Ingen match for mail fra '{}' (emne: '{}')", mail.getFromEmail(), mail.getSubject());
                ingenMatch.add(mail.getFromEmail());
                continue;
            }

            matched++;
            Vendor vendor = vendorOpt.get();
            ReplyStatus status = analysisService.analyse(mail.getSubject(), mail.getBody());

            switch (status) {
                case JA     -> ja++;
                case NEJ    -> nej++;
                case UKENDT -> ukendt++;
            }

            try {
                updateService.updateReply(excelPath, vendor, mail, status);
                log.info("Opdaterede '{}' → {} (fra: {})", vendor.getName(), status, mail.getFromEmail());
            } catch (Exception e) {
                log.error("Fejl ved opdatering af Excel for '{}': {}", vendor.getName(), e.getMessage());
            }
        }

        log.info("Resultat: {} mails behandlet, {} matchet, JA={}, NEJ={}, UKENDT={}",
                mails.size(), matched, ja, nej, ukendt);

        if (!ingenMatch.isEmpty()) {
            log.warn("Mails uden match ({}): {}", ingenMatch.size(), String.join(", ", ingenMatch));
        }

        System.out.printf("Færdig: %d mails hentet, %d matchet. JA=%d, NEJ=%d, UKENDT=%d%n",
                mails.size(), matched, ja, nej, ukendt);
    }
}
