package app;

import app.entities.Vendor;
import app.services.*;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String EXCEL_PATH = "data/Vendors.xlsx";

    public static void main(String[] args) throws Exception {
        System.out.println("Vælg funktion:");
        System.out.println("  0 = Opret/opdater kolonneoverskrifter i Excel");
        System.out.println("  1 = Generer mail-filer fra Excel");
        System.out.println("  2 = Behandl svar fra lokale filer (regelbaseret)");
        System.out.println("  3 = Behandl svar fra lokale filer (LLM via Ollama)");
        System.out.println("  4 = Behandl svar fra IMAP-mailbox");
        System.out.print("Dit valg: ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "0" -> setupHeaders();
            case "1" -> generateMails();
            case "2" -> processLocalReplies(new ReplyAnalysisService());
            case "3" -> processLocalReplies(new LlmReplyAnalysisService(new OllamaClient()));
            case "4" -> processImapReplies();
            default  -> System.out.println("Ukendt valg: " + choice);
        }
    }

    private static void setupHeaders() throws Exception {
        new ExcelHeaderService().applyHeaders(Path.of(EXCEL_PATH));
        System.out.println("Kolonneoverskrifter opdateret i " + EXCEL_PATH);
    }

    private static void generateMails() throws Exception {
        VendorService vendorService = new VendorService();
        List<Vendor> vendors = vendorService.loadVendors();

        MailTemplate template = MailTemplate.fromFile("src/main/resources/mail_template.txt");
        MailFileService mailFileService = new MailFileService(Path.of("output/mails"));
        ExcelUpdateService excelUpdateService = new ExcelUpdateService(EXCEL_PATH);

        MailGeneratorService generator = new MailGeneratorService(template, mailFileService, excelUpdateService);
        generator.generateAll(vendors);
    }

    private static void processLocalReplies(ReplyAnalyser analyser) throws Exception {
        VendorService vendorService = new VendorService();
        List<Vendor> vendors = vendorService.loadVendors();

        LocalIncomingMailService localMailService = new LocalIncomingMailService(
                Path.of("input/mails"), vendors
        );

        ExcelReplyUpdateService updateService = new ExcelReplyUpdateService();
        ProcessIncomingRepliesService processor = new ProcessIncomingRepliesService(
                localMailService, vendorService, new CustomerMatcherService(),
                analyser, updateService, Path.of(EXCEL_PATH)
        );

        processor.processReplies();
    }

    private static void processImapReplies() throws Exception {
        // Udfyld dine IMAP-oplysninger her
        IncomingMailService incomingMailService = new IncomingMailService(
                "imap.gmail.com",   // host
                993,                // port
                "din@email.dk",     // brugernavn
                "dit-app-password", // adgangskode
                "INBOX",            // mappe
                true                // SSL
        );

        VendorService vendorService = new VendorService();
        ExcelReplyUpdateService updateService = new ExcelReplyUpdateService();
        ProcessIncomingRepliesService processor = new ProcessIncomingRepliesService(
                incomingMailService, vendorService, new CustomerMatcherService(),
                new LlmReplyAnalysisService(new OllamaClient()), updateService, Path.of(EXCEL_PATH)
        );

        processor.processReplies();
    }
}
