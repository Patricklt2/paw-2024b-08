package ar.edu.itba.paw.models;

import java.sql.Timestamp;

/**
 * Represents an answer to a thread.
 */
public class UserAnswer extends UserContentWithAttachments {
    private final String threadID;

    /**
     * @param id        The identifier of the answer.
     * @param userID    The identifier of the user that created the answer.
     * @param threadID  The identifier of the thread that the answer belongs to.
     * @param body      The body of the answer.
     * @param createdAt The creation date of the answer.
     */
    public UserAnswer(final long id, final long userID, final String threadID, final String body,
            final Timestamp createdAt) {
        super(id, userID, body, createdAt);

        this.threadID = threadID;
    }

    /**
     * @return The identifier of the thread that the answer belongs to.
     */
    public String getThreadID() {
        return threadID;
    }
}
