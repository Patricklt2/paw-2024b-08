package ar.edu.itba.paw.services;

import java.util.Map;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.UserWithoutRoles;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@PropertySource({ "classpath:application.properties" })
public class EmailServiceImpl implements EmailService {
    @Value("${mail.username}")
    private String email;

    @Autowired
    private JavaMailSender sender;

    @Autowired
    private TemplateEngine templateEngine;

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Async
    private void sendTemplate(String to, String subject, Map<String, Object> templateModel, String templateName) {

        Context context = new Context();
        context.setVariables(templateModel);
        String body = templateEngine.process(templateName, context);

        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            helper.setFrom(email);

            sender.send(message);

            LOGGER.info("Template email {} sent to {}", templateName, to);
        } catch (MessagingException e) {
            // TODO: catch
            LOGGER.error("Error sending template email", e);
        }
    }

    @Async
    @Override
    public void sendEmailValidation(UserWithoutRoles user, EmailValidation validation) {
        this.sendTemplate(
                user.getEmail(),
                "Verificá tu cuenta de ITBA Exchange",
                Map.of("url", getVerificationUrl(validation), "username", user.getUsername()),
                "verificationEmailTemplate");
    }

    @Async
    @Override
    public void sendReplyNotification(UserThread thread, UserAnswer answer) {
        this.sendTemplate(
                thread.getUser().getEmail(),
                "A thread you own has been replied to!",
                Map.of(
                        "thread_name", thread.getTitle(),
                        "answer_body", answer,
                        "url", getThreadUrl(thread)),
                "responseEmailTemplate");
    }

    private static final String BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024b-08";

    private String getVerificationUrl(final EmailValidation v) {
        return String.format("%s/verify/%s", BASE_URL, v.getToken());
    }

    private String getThreadUrl(final UserThread t) {
        return String.format("%s/thread/%d", BASE_URL, t.getId());
    }
}
