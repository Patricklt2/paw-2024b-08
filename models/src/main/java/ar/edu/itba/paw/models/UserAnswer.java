package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

/**
 * Represents an answer to a thread.
 */
public class UserAnswer extends UserContentWithAttachments {
    private final Long threadId;
    private final long votesCount;
    private final long level;
    private final boolean hasReplies;

    /**
     * @param id          The identifier of the answer.
     * @param user        The user that created the answer.
     * @param threadId    The identifier of the thread that the answer belongs to.
     * @param body        The body of the answer.
     * @param createdAt   The creation date of the answer.
     * @param attachments The attachments ids of the answer.
     * @param votesCount  The amount of votes the answer has.
     * @param isHidden    Whether the content should be shown or not.
     * @param level       Indicates the level in the reply hierarchy
     * @param hasReplies  Indicates whether an answer has replies or not.
     */
    public UserAnswer(final long id, final UserWithoutRoles user, final long threadId, final String body,
            final Timestamp createdAt, final List<Long> attachments, final long votesCount, final boolean isHidden,
                      final long level, final boolean hasReplies) {
        super(id, user, body, createdAt, isHidden);

        this.level = level;
        this.hasReplies = hasReplies;
        this.threadId = threadId;
        this.votesCount = votesCount;
        this.setAttachments(attachments);
    }

    /**
     * @param id          The identifier of the answer.
     * @param user        The user that created the answer.
     * @param threadId    The identifier of the thread that the answer belongs to.
     * @param body        The body of the answer.
     * @param createdAt   The creation date of the answer.
     * @param attachments The attachments ids of the answer.
     */
    public UserAnswer(final long id, final UserWithoutRoles user, final long threadId, final String body,
            final Timestamp createdAt, final List<Long> attachments) {
        this(id, user, threadId, body, createdAt, attachments, 1, false, 0, false);
    }

    /**
     * @return The identifier of the thread that the answer belongs to.
     */
    public Long getThreadId() {
        return threadId;
    }

    /**
     * @return The votes count of the answer.
     */
    public Long getVotesCount() {
        return votesCount;
    }

    /**
     * @return The level of the answer.
     */
    public long getLevel() {return level;}

    /**
     * @return Whether the answer has replies.
     */
    public boolean getHasReplies() {return hasReplies;}

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserAnswer other))
            return false;

        return Objects.equals(threadId, other.getThreadId()) &&
                Objects.equals(votesCount, other.getVotesCount()) &&
                Objects.equals(level, other.getLevel()) &&
                Objects.equals(hasReplies, other.hasReplies);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getUser(), getBody(), getCreatedAt(), getIsHidden(), threadId, votesCount, level, hasReplies);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, threadId=%d, body_hash=%s, votesCount=%s, hidden=%b, level=%d, hasReplies=%b]",
                getClass().getSimpleName(), getId(), getUser(), getThreadId(), getBody().hashCode(), getVotesCount(),
                getIsHidden(), getLevel(), getHasReplies());
    }
}
