package ar.edu.itba.paw.models;

import java.util.UUID;

/**
 * Represents a user created content with a {@code userID}, {@code body} and
 * {@code createdAt} timestamp.
 */
public abstract class UserContent extends Identified<UUID> {
    private final String userID;
    private final String body;
    private final String createdAt;

    /**
     * @param id        The identifier of the user created content.
     * @param userID    The identifier of the user that created the content.
     * @param body      The body of the content.
     * @param createdAt The creation date of the content.
     */
    public UserContent(final UUID id, final String userID, final String body, final String createdAt) {
        super(id);

        this.userID = userID;
        this.body = body;
        this.createdAt = createdAt;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public String getUserID() {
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
    public String getCreatedAt() {
        return createdAt;
    }
}
