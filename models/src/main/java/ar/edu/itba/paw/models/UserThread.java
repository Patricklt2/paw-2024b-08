package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

/**
 * Represents a thread.
 */
public class UserThread extends UserContentWithAttachments {
    private final String title;
    private final Long correct;
    private final long answerCount;
    private final boolean isClosed;

    private List<Tag> tags = null;

    /**
     * @param id          The identifier of the thread.
     * @param user        The user that created the thread.
     * @param title       The title of the thread.
     * @param body        The body of the thread.
     * @param createdAt   The creation date of the thread.
     * @param correct     The identifier of the correct answer to the thread, or
     *                    null if there is no correct answer.
     * @param isClosed    The status of the thread.
     * @param answerCount The amount of answers in the thread.
     * @param isHidden    Whether the content should be shown or not.
     */
    public UserThread(final long id, final UserWithoutRoles user, final String title, final String body,
            final Timestamp createdAt, final Long correct, final boolean isClosed, final long answerCount,
            final boolean isHidden) {
        super(id, user, body, createdAt, isHidden);

        this.isClosed = isClosed;
        this.title = title;
        this.correct = correct;
        this.answerCount = answerCount;
    }

    /**
     * @param id          The identifier of the thread.
     * @param user        The user that created the thread.
     * @param title       The title of the thread.
     * @param body        The body of the thread.
     * @param createdAt   The creation date of the thread.
     * @param correct     The identifier of the correct answer to the thread, or
     *                    null if there is no correct answer (0 defaults to null).
     * @param isClosed    The status of the thread.
     * @param answerCount The amount of answers in the thread.
     * @param tags        The tags of the thread.
     * @param attachments The attachments of the thread.
     * @param isHidden    Whether the content should be shown or not.
     */
    public UserThread(final long id, final UserWithoutRoles user, final String title, final String body,
            final Timestamp createdAt, final Long correct, final boolean isClosed, final long answerCount,
            final List<Tag> tags, final List<Long> attachments, final boolean isHidden) {
        super(id, user, body, createdAt, isHidden);

        this.isClosed = isClosed;
        this.title = title;
        this.correct = correct != 0 ? correct : null;
        this.answerCount = answerCount;
        this.tags = tags;
        this.setAttachments(attachments);
    }

    public UserThread(final long id, final UserWithoutRoles user, final String title, final String body,
            final Timestamp createdAt, final Long correct) {
        this(id, user, title, body, createdAt, correct, false, 0, false);
    }

    /**
     * @return The title of the thread.
     */
    public String getTitle() {
        return title;
    }

    /**
     * @return The amount of answers in the Thread.
     */
    public long getAnswerCount() {
        return answerCount;
    }

    /**
     * @return True if the thread is Closed, False if it isn't.
     */
    public boolean getIsClosed() {
        return isClosed;
    }

    /**
     * @return The identifier of the correct answer to the thread, or null if there
     *         is no correct answer.
     */
    public Long getCorrect() {
        return correct;
    }

    /**
     * @return The username of the owner of the thread.
     */
    public String getOwner() {
        return getUser().getUsername();
    }

    /**
     * @param tags The tags of the thread.
     * @throws IllegalStateException    If the tags are already set.
     * @throws IllegalArgumentException If the tags are null.
     */
    public void setTags(final List<Tag> tags) {
        if (this.tags != null) {
            throw new IllegalStateException("Tags is already set");
        }

        if (tags == null) {
            throw new IllegalArgumentException("Tags cannot be null");
        }

        this.tags = tags;
    }

    /**
     * @return The tags of the thread.
     * @throws IllegalStateException If the tags are not set.
     */
    public List<Tag> getTags() {
        if (tags == null) {
            throw new IllegalStateException("Tags not set");
        }

        return tags;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserThread other))
            return false;

        return Objects.equals(title, other.getTitle()) &&
                Objects.equals(correct, other.getCorrect()) &&
                Objects.equals(tags, other.getTags());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getUser(), getBody(), getCreatedAt(), title, correct, tags, getIsHidden());
    }

    @Override
    public String toString() {
        return String.format(
                "%s[id=%d, title=%s, body_hash=%s, user=%s, correct=%d, closed=%b, tags=%s, attachments=%s, hidden=%s]",
                getClass().getSimpleName(), getId(), getTitle(), getBody().hashCode(), getUser(), getCorrect(),
                getIsClosed(), getTags(), getAttachments(), getIsHidden());
    }
}
