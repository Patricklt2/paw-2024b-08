package ar.edu.itba.paw.services;

import java.util.Map;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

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
    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setFrom(email);
        message.setText(text);
        sender.send(message);

        LOGGER.info("Simple email sent to {}", to);
    }

    @Async
    @Override
    public void sendSimpleMessageTemplate(String to, String subject, Map<String, Object> templateModel,
            String templateName) {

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
}
