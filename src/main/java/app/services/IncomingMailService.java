package app.services;

import app.entities.IncomingMail;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMultipart;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class IncomingMailService implements IncomingMailProvider {

    private static final Logger log = LogManager.getLogger(IncomingMailService.class);

    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String folder;
    private final boolean ssl;

    public IncomingMailService(String host, int port, String username, String password, String folder, boolean ssl) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.folder = folder;
        this.ssl = ssl;
    }

    public List<IncomingMail> fetchMails() throws MessagingException {
        Properties props = buildProperties();
        Session session = Session.getInstance(props);
        List<IncomingMail> result = new ArrayList<>();

        try (Store store = session.getStore("imap")) {
            store.connect(host, username, password);

            try (Folder inbox = store.getFolder(folder)) {
                inbox.open(Folder.READ_WRITE);
                Message[] messages = inbox.getMessages();
                log.info("Fandt {} beskeder i {}", messages.length, folder);

                for (Message message : messages) {
                    try {
                        IncomingMail mail = toIncomingMail(message);
                        result.add(mail);
                        message.setFlag(Flags.Flag.SEEN, true);
                    } catch (Exception e) {
                        log.error("Kunne ikke læse besked: {}", e.getMessage());
                    }
                }
            }
        }

        return result;
    }

    private IncomingMail toIncomingMail(Message message) throws MessagingException, IOException {
        String messageId = getHeader(message, "Message-ID");
        String fromEmail = extractFromEmail(message);
        String subject = message.getSubject() != null ? message.getSubject() : "";
        String body = extractBody(message);
        LocalDateTime receivedAt = message.getReceivedDate() != null
                ? message.getReceivedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                : LocalDateTime.now();

        return new IncomingMail(messageId, fromEmail, subject, body, receivedAt);
    }

    private String extractFromEmail(Message message) throws MessagingException {
        Address[] from = message.getFrom();
        if (from == null || from.length == 0) return "";
        if (from[0] instanceof InternetAddress ia) {
            return ia.getAddress();
        }
        return from[0].toString();
    }

    private String extractBody(Part part) throws MessagingException, IOException {
        if (part.isMimeType("text/plain")) {
            return (String) part.getContent();
        }
        if (part.isMimeType("multipart/*")) {
            MimeMultipart multipart = (MimeMultipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                String text = extractBody(multipart.getBodyPart(i));
                if (!text.isBlank()) return text;
            }
        }
        return "";
    }

    private String getHeader(Message message, String name) throws MessagingException {
        String[] headers = message.getHeader(name);
        return (headers != null && headers.length > 0) ? headers[0] : "";
    }

    private Properties buildProperties() {
        Properties props = new Properties();
        String protocol = ssl ? "imaps" : "imap";
        props.put("mail.store.protocol", protocol);
        props.put("mail." + protocol + ".host", host);
        props.put("mail." + protocol + ".port", String.valueOf(port));
        if (ssl) {
            props.put("mail.imaps.ssl.enable", "true");
        }
        return props;
    }
}
