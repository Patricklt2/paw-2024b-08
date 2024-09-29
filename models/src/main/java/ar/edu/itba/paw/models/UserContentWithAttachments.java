package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

/**
 * Represents a user created content with attachments (a list of the
 * attachments' ids).
 */
public abstract class UserContentWithAttachments extends UserContent {
    private List<Long> attachments;

    /**
     * @param id        The identifier of the user created content.
     * @param user      The user that created the content.
     * @param body      The body of the content.
     * @param createdAt The creation date of the content.
     * @param isHidden  Whether the content should be shown or not.
     */
    public UserContentWithAttachments(final long id, final UserWithoutRoles user, final String body,
            final Timestamp createdAt, final boolean isHidden) {
        super(id, user, body, createdAt, isHidden);
    }

    /**
     * @param attachments The attachments of the user created content.
     * @throws IllegalArgumentException If the attachments are null.
     */
    public void setAttachments(final List<Long> attachments) {
        if (attachments == null) {
            throw new IllegalArgumentException("Attachments cannot be null");
        }

        this.attachments = attachments;
    }

    /**
     * @return The attachment ids' list.
     * @throws IllegalStateException If the attachments are not set.
     */
    public List<Long> getAttachments() {
        if (attachments == null) {
            throw new IllegalStateException("Attachments not set");
        }

        return attachments;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserContentWithAttachments other))
            return false;

        return Objects.equals(attachments, other.getAttachments());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getUser(), getBody(), getCreatedAt(), getIsHidden(), attachments);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, user=%s, body_hash=%s]", getClass().getSimpleName(), getId().toString(),
                getUser().getUsername(), getBody().hashCode());
    }
}
