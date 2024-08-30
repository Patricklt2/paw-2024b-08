package ar.edu.itba.paw.models;

import java.sql.Timestamp;

/**
 * Represents a user created content with a {@code userID}, {@code body} and
 * {@code createdAt} timestamp.
 */
public abstract class UserContent extends Identified<Long> {
    private final long userID;
    private final String body;
    private final Timestamp createdAt;

    /**
     * @param id        The identifier of the user created content.
     * @param userID    The identifier of the user that created the content.
     * @param body      The body of the content.
     * @param createdAt The creation date of the content.
     */
    public UserContent(final long id, final long userID, final String body, final Timestamp createdAt) {
        super(id);

        this.userID = userID;
        this.body = body;
        this.createdAt = createdAt;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public long getUserID() {
        return userID;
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
