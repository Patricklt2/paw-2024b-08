package ar.edu.itba.paw.services;

import java.util.Locale;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.User;

public interface EmailService {
    /**
     * Sends an email to the user with the validation link
     *
     * @param user       the user to send the email to
     * @param validation the validation data
     * @param locale     the locale to use for the email
     */
    void sendEmailValidation(final User user, final EmailValidation validation, final Locale locale);

    /**
     * Sends an email to the owner of the thread when a new answer is posted
     *
     * @param thread the thread that is being replied to
     * @param answer the answer that is being sent
     * @param locale the locale to use for the email
     */
    void sendReplyNotification(final UserThread thread, final UserAnswer answer, final Locale locale);

    /**
     * Sends an email to the owner of the thread when a new answer is posted
     *
     * @param answer the answer that is being replied to
     * @param reply  the answer that is being sent
     * @param locale the locale to use for the email
     */
    void sendAnswerReplyNotification(final UserAnswer answer, final UserAnswer reply, final Locale locale);

    /**
     * Sends an email in a schedule
     */
    void sendWeeklySummary();
}
