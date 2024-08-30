package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserThreadDao {
    /**
     * Creates a new UserThread in the DB
     * 
     * @param user        The user that is creating the thread.
     * @param title       The thread's title.
     * @param body        The thread's body.
     * @param tags        The thread's tags.
     * @param attachments The thread's attachments.
     * @throws IllegalStateException If the generated keys are not found.
     * @throws InvalidEntryException If the user doesn't exist.
     * @throws InvalidEntryException If the tag doesn't exist.
     * @return The newly created thread.
     */
    UserThread create(final User user, final String title, final String body, final List<Tag> tags,
            final List<byte[]> attachments);

    /**
     * Get the UserThread by id in the DB
     * 
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    Optional<UserThread> get(final long id);

    /**
     * Adds a new answer to the thread
     * 
     * @param thread The thread to add the answer to.
     * @param user   The user that is answering.
     * @param answer The answer body.
     * @return The newly created answer.
     * @throws IllegalArgumentException If the answer is empty.
     * @throws InvalidEntryException    If the user already replied to the thread.
     */
    UserAnswer addAnswer(final UserThread thread, final User user, final String answer);
}
