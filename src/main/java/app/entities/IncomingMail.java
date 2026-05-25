package app.entities;

import java.time.LocalDateTime;

public class IncomingMail {
    private final String messageId;
    private final String fromEmail;
    private final String subject;
    private final String body;
    private final LocalDateTime receivedAt;
    private final int vendorRowNumber; // -1 = ukendt (IMAP), >= 0 = sat af LocalIncomingMailService

    public IncomingMail(String messageId, String fromEmail, String subject, String body, LocalDateTime receivedAt) {
        this(messageId, fromEmail, subject, body, receivedAt, -1);
    }

    public IncomingMail(String messageId, String fromEmail, String subject, String body, LocalDateTime receivedAt, int vendorRowNumber) {
        this.messageId = messageId;
        this.fromEmail = fromEmail;
        this.subject = subject;
        this.body = body;
        this.receivedAt = receivedAt;
        this.vendorRowNumber = vendorRowNumber;
    }

    public String getMessageId() { return messageId; }
    public String getFromEmail() { return fromEmail; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public int getVendorRowNumber() { return vendorRowNumber; }

    @Override
    public String toString() {
        return "IncomingMail{from='" + fromEmail + "', subject='" + subject + "', receivedAt=" + receivedAt + "}";
    }
}
