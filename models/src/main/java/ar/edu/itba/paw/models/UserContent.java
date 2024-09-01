package ar.edu.itba.paw.models;

import java.sql.Timestamp;

/**
 * Represents a user created content with a {@code userId}, {@code body} and
 * {@code createdAt} timestamp.
 */
public abstract class UserContent extends Identified<Long> {
    private final long userId;
    private final String body;
    private final Timestamp createdAt;

    /**
     * @param id        The identifier of the user created content.
     * @param userId    The identifier of the user that created the content.
     * @param body      The body of the content.
     * @param createdAt The creation date of the content.
     */
    public UserContent(final long id, final long userId, final String body, final Timestamp createdAt) {
        super(id);

        this.userId = userId;
        this.body = body;
        this.createdAt = createdAt;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public long getUserId() {
        return userId;
    }

    /**
     * @return The body of the content.
     */
    public String getBody() {
        return body;
    }

    /**
     * @return The creation date of the content.
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }
}
