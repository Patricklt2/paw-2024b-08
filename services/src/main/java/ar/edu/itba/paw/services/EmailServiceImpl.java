package ar.edu.itba.paw.services;

import java.util.Locale;
import java.util.Map;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.User;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@PropertySource({ "classpath:mail.properties" })
public class EmailServiceImpl implements EmailService {
    @Value("${mail.username}")
    private String email;

    @Value("${misc.baseurl}")
    private String baseurl;

    @Autowired
    private JavaMailSender sender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private MessageSource messageSource;

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    private void sendTemplate(final String to, final String subject, final Map<String, Object> templateModel,
            final String templateName, final Locale locale) {
        Context context = new Context(locale);
        context.setVariables(templateModel);
        context.setVariable("baseurl",baseurl);
        context.setVariable("lang", locale.getLanguage());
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
            // TODO: catch (or nah)
            LOGGER.error("Error sending template email", e);
        }
    }

    @Async
    @Override
    public void sendEmailValidation(final User user, final EmailValidation validation,
            final Locale locale) {
        this.sendTemplate(
                user.getEmail(),
                messageSource.getMessage("email.verify.subject", null, locale),
                Map.of(
                        "url", getVerificationUrl(validation),
                        "username", user.getUsername()),
                "verificationEmailTemplate",
                locale);
    }

    @Async
    @Override
    public void sendReplyNotification(final UserThread thread, final UserAnswer answer, final Locale locale) {
        this.sendTemplate(
                thread.getUser().getEmail(),
                messageSource.getMessage("email.response.subject", null, locale),
                Map.of(
                        "thread_name", thread.getTitle(),
                        "answer_body", answer.getBody(),
                        "url", getThreadUrl(thread)),
                "responseEmailTemplate",
                locale);
    }

    @Async
    @Override
    public void sendAnswerReplyNotification(final UserAnswer answer, final UserAnswer reply, final Locale locale) {
        UserThread thread = answer.getThread();

        this.sendTemplate(
                answer.getUser().getEmail(),
                messageSource.getMessage("email.response.answer.subject", null, locale),
                Map.of(
                        "thread_name", thread.getTitle(),
                        "answer_body", answer.getBody(),
                        "reply_body", reply.getBody(),
                        "reply_user", reply.getUser().getUsername(),
                        "url", getThreadAnswerUrl(thread, answer)),
                "answerReplyEmailTemplate",
                locale);
    }

    private String getVerificationUrl(final EmailValidation v) {
        return String.format("%s/verify/%s", baseurl, v.getToken());
    }

    private String getThreadUrl(final UserThread t) {
        return String.format("%s/thread/%d", baseurl, t.getId());
    }

    private String getThreadAnswerUrl(final UserThread t, final UserAnswer a) {
        return String.format("%s/thread/%d/answer/%d", baseurl, t.getId(), a.getId());
    }
}
