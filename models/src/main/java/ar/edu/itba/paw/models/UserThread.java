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

    private List<Tag> tags = null;

    /**
     * @param id        The identifier of the thread.
     * @param user      The user that created the thread.
     * @param title     The title of the thread.
     * @param body      The body of the thread.
     * @param createdAt The creation date of the thread.
     * @param correct   The identifier of the correct answer to the thread, or
     *                  null if there is no correct answer.
     */
    public UserThread(final long id, final UserWithoutRoles user, final String title, final String body,
            final Timestamp createdAt, final Long correct) {
        super(id, user, body, createdAt);

        this.title = title;
        this.correct = correct;
    }

    /**
     * @return The title of the thread.
     */
    public String getTitle() {
        return title;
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
    public String getOwner(){return getUser().getUsername();}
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
        return Objects.hash(getId(), getUser(), getBody(), getCreatedAt(), title, correct, tags);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, title=%s, user=%s]", getClass().getSimpleName()
                , getId().toString(), title, getUser().getUsername());
    }
}
