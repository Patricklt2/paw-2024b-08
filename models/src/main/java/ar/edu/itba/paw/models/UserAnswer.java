package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

/**
 * Represents an answer to a thread.
 */
public class UserAnswer extends UserContentWithAttachments {
    private final Long threadId;

    /**
     * @param id        The identifier of the answer.
     * @param userId    The identifier of the user that created the answer.
     * @param threadId  The identifier of the thread that the answer belongs to.
     * @param body      The body of the answer.
     * @param createdAt The creation date of the answer.
     */
    public UserAnswer(final long id, final long userId, final long threadId, final String body,
            final Timestamp createdAt) {
        super(id, userId, body, createdAt);

        this.threadId = threadId;
    }

    /**
     * @return The identifier of the thread that the answer belongs to.
     */
    public Long getThreadId() {
        return threadId;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserAnswer other))
            return false;

        return Objects.equals(threadId, other.getThreadId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getUserId(), getBody(), getCreatedAt(), threadId);
    }
}
