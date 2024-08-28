package ar.edu.itba.paw.models;

import java.util.List;
import java.util.UUID;

/**
 * Represents a thread.
 */
public class UserThread extends UserContentWithAttachments {
    private final String title;
    private final List<Tag> tags;
    private final String correct;

    /**
     * @param id          The identifier of the thread.
     * @param userID      The identifier of the user that created the thread.
     * @param title       The title of the thread.
     * @param body        The body of the thread.
     * @param createdAt   The creation date of the thread.
     * @param attachments The attachments of the thread.
     * @param correct     The identifier of the correct answer to the thread.
     */
    public UserThread(final UUID id, final String userID, final String title, final String body,
            final String createdAt, final List<String> attachments, final List<Tag> tags, final String correct) {
        super(id, userID, body, createdAt, attachments);

        this.title = title;
        this.tags = tags;
        this.correct = correct;
    }

    /**
     * @return The title of the thread.
     */
    public String getTitle() {
        return title;
    }

    /**
     * @return The identifier of the correct answer to the thread.
     */
    public String getCorrect() {
        return correct;
    }

    /**
     * @return The tags of the thread.
     */
    public List<Tag> getTags() {
        return tags;
    }
}
