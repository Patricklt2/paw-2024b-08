package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.UserWithoutRoles;

public interface EmailService {
    /**
     * Sends an email to the user with the validation link
     *
     * @param user       the user to send the email to
     * @param validation the validation data
     */
    void sendEmailValidation(final UserWithoutRoles user, final EmailValidation validation);

    /**
     * Sends an email to the owner of the thread when a new answer is posted
     *
     * @param thread the thread that is being replied
     * @param answer the answer that is being sent
     */
    void sendReplyNotification(final UserThread thread, final UserAnswer answer);
}
