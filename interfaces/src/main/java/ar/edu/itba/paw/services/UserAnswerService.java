package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;

public interface UserAnswerService {
    /**
     * Adds a new answer to the thread
     * 
     * @param thread The thread to add the answer to.
     * @param user   The user that is answering.
     * @param answer The answer body.
     * @return The newly created answer.
     * @throws IllegalArgumentException        If the answer is empty.
     * @throws DataIntegrityViolationException If the user already replied to the
     *                                         thread.
     */
    UserAnswer create(final UserThread thread, final User user, final String answer);
}
