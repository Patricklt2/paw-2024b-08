package ar.edu.itba.paw.services;

import java.util.Map;

public interface EmailService {
    void sendSimpleMessage(String to, String subject, String text);

    void sendSimpleMessageTemplate(String to, String subject, Map<String, Object> templateModel, String templateName);
}
