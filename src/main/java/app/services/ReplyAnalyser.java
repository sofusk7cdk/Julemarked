package app.services;

import app.entities.ReplyStatus;

public interface ReplyAnalyser {
    ReplyStatus analyse(String subject, String body) throws Exception;
}
