package app.services;

import app.entities.IncomingMail;

import java.util.List;

public interface IncomingMailProvider {
    List<IncomingMail> fetchMails() throws Exception;
}
