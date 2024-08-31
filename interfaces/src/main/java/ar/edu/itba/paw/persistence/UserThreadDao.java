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
     * Retrieve a UserThread by its id in the DB
     * 
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    Optional<UserThread> findById(final long id);

    /**
     * Marks the answer as correct
     *
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
     * @throws InvalidEntryException If an answer is already marked as correct.
     */
    void markCorrect(final UserThread thread, final UserAnswer answer);
}
