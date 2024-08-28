package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
    Optional<UserThread> get(final UUID id);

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
    UserAnswer addAnswer(final UserThread thread, final User user, final String answer);
}
