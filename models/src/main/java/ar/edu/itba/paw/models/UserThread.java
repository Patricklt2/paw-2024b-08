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
     * @param userId    The identifier of the user that created the thread.
     * @param title     The title of the thread.
     * @param body      The body of the thread.
     * @param createdAt The creation date of the thread.
     * @param correct   The identifier of the correct answer to the thread, or
     *                  null if there is no correct answer.
     */
    public UserThread(final long id, final long userId, final String title, final String body,
            final Timestamp createdAt, final Long correct) {
        super(id, userId, body, createdAt);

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
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        UserThread other = (UserThread) obj;
        return Objects.equals(this.getId(), other.getId()) &&
                Objects.equals(this.getUserId(), other.getUserId()) &&
                Objects.equals(this.getTitle(), other.getTitle()) &&
                Objects.equals(this.getBody(), other.getBody()) &&
                Objects.equals(this.getCreatedAt(), other.getCreatedAt()) &&
                Objects.equals(this.getCorrect(), other.getCorrect()) &&
                Objects.equals(this.getTags(), other.getTags());
    }
}
