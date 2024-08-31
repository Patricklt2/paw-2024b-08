package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;

public interface UserThreadService {
    /**
     * Creates a new UserThread in the service
     * 
     * @param user  The user that is creating the thread.
     * @param title The thread's title.
     * @param body  The thread's body.
     * @return The newly created thread.
     */
    UserThread create(final User user, final String title, final String body, final List<Tag> tags);

    /**
     * Get the UserThread by id in the service
     * 
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    Optional<UserThread> findById(final long id);

    /**
     * Marks the answer as correct
     *
     * @param answer The answer to mark as correct.
     * @throws DataIntegrityViolationException If an answer is already marked as
     *                                         correct.
     */
    void markCorrect(final UserAnswer answer);
}
