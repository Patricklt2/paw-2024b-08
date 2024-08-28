package ar.edu.itba.paw.models;

import java.util.List;
import java.util.UUID;

/**
 * Represents an answer to a thread.
 */
public class UserAnswer extends UserContentWithAttachments {
    private final String threadID;

    /**
     * @param id          The identifier of the answer.
     * @param userID      The identifier of the user that created the answer.
     * @param threadID    The identifier of the thread that the answer belongs to.
     * @param body        The body of the answer.
     * @param createdAt   The creation date of the answer.
     * @param attachments The attachments of the answer.
     */
    public UserAnswer(final UUID id, final String userID, final String threadID, final String body,
            final String createdAt, final List<String> attachments) {
        super(id, userID, body, createdAt, attachments);

        this.threadID = threadID;
    }

    /**
     * @return The identifier of the thread that the answer belongs to.
     */
    public String getThreadID() {
        return threadID;
    }
}
