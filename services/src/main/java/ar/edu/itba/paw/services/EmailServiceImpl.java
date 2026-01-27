package ar.edu.itba.paw.services;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.mail.MessagingException;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.owasp.html.Sanitizers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.PropertySource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.User;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import ar.edu.itba.paw.models.Community;

@Service
@PropertySource({ "classpath:mail.properties" })
@SuppressWarnings("null")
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

    @Lazy
    @Autowired
    private UserService userService;

    @Lazy
    @Autowired
    private CommunityService communityService;

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    private void sendTemplate(final String to, final String subject, final Map<String, Object> templateModel,
            final String templateName, final Locale locale) {
        final var context = new Context(locale);
        context.setVariables(templateModel);
        context.setVariable("baseurl", baseurl);
        context.setVariable("lang", locale.getLanguage());

        final var body = templateEngine.process(templateName, context);
        if (body == null || body.isBlank()) {
            LOGGER.error("Error processing email template {}", templateName);
            return;
        }

        try {
            final var message = sender.createMimeMessage();
            final var helper = new MimeMessageHelper(message, true, "UTF-8");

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
                        "answer_body", markdownToSafeHtml(answer.getBody()),
                        "url", getThreadUrl(thread)),
                "responseEmailTemplate",
                locale);
    }

    @Async
    @Override
    public void sendAnswerReplyNotification(final UserAnswer answer, final UserAnswer reply, final Locale locale) {
        final var thread = answer.getThread();

        this.sendTemplate(
                answer.getUser().getEmail(),
                messageSource.getMessage("email.response.answer.subject", null, locale),
                Map.of(
                        "thread_name", thread.getTitle(),
                        "answer_body", markdownToSafeHtml(answer.getBody()),
                        "reply_body", markdownToSafeHtml(reply.getBody()),
                        "reply_user", reply.getUser().getUsername(),
                        "url", getThreadAnswerUrl(thread, answer)),
                "answerReplyEmailTemplate",
                locale);
    }

    @Async
    @Override
    @Transactional(readOnly = true)
    @Scheduled(cron = "00 00 18 * * fri")
    public void sendWeeklySummary() {
        LOGGER.info("Sending weekly email summary");

        LOGGER.debug("Getting all users");

        LOGGER.debug("Getting latest thread per community");
        final var latest = communityService.getOneWeeklyThreadPerCommunity();

        int page = 1;
        List<User> users;
        do {
            users = userService.getAllUsersPaginated(page++, 50).getContent();
            for (final var user : users) {
                LOGGER.debug("Sending weekly email to {}", user);

                final var locale = Locale.forLanguageTag(user.getLanguage().toString());
                final var communities = user.getCommunities();

                final var threads = new ArrayList<Map<String, String>>();

                for (Community c : communities) {
                    LOGGER.debug("Checking community {}", c);

                    final var t = latest.get(c);

                    if (t != null) {
                        threads.add(Map.of(
                                "community", c.getCommunity(),
                                "title", t.getTitle(),
                                "pfp", getThreadPfpUrl(t),
                                "url", getThreadUrl(t)));
                    }

                    if (threads.size() >= 5) {
                        break;
                    }
                }

                if (!threads.isEmpty()) {
                    LOGGER.debug("Sending weekly email to {}", user);

                    this.sendTemplate(
                            user.getEmail(),
                            messageSource.getMessage("email.weekly.subject", null, locale),
                            Map.of(
                                    "threads", threads,
                                    "url", getCommunitiesUrl()),
                            "weeklyEmailTemplate",
                            locale);
                }
            }
        } while (!users.isEmpty());
    }

    private String getVerificationUrl(final EmailValidation v) {
        var username = v.getUser().getUsername();
        try {
            username = URLEncoder.encode(v.getUser().getUsername(), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            // If encoding fails, don't
        }

        return String.format("%s/verify?token=%s&user=%s", baseurl, v.getToken(), username);
    }

    private String getThreadUrl(final UserThread t) {
        return String.format("%s/thread/%d", baseurl, t.getId());
    }

    private String getThreadAnswerUrl(final UserThread t, final UserAnswer a) {
        return String.format("%s/thread/%d", baseurl, t.getId(), a.getId());
    }

    private String getThreadPfpUrl(final UserThread t) {
        final Long pfp = t.getUser().getProfilePicture();
        return String.format("%s/api/images/%d", baseurl, pfp != null ? 5 : 5);
    }

    private String getCommunitiesUrl() {
        return String.format("%s/community", baseurl);
    }

    // Ngl, I can't think of any better place to write this
    private static String markdownToSafeHtml(final String md) {
        final var parser = Parser.builder().build();
        final var document = parser.parse(md);

        final var renderer = HtmlRenderer.builder().build();
        final var unsafeHtml = renderer.render(document);

        final var policy = Sanitizers.BLOCKS
                .and(Sanitizers.FORMATTING)
                .and(Sanitizers.LINKS)
                .and(Sanitizers.IMAGES);

        return policy.sanitize(unsafeHtml);
    }
}
