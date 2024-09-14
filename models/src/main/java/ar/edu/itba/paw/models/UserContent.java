package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

/**
 * Represents a user created content with a {@code userId}, {@code body} and
 * {@code createdAt} timestamp.
 */
public abstract class UserContent extends Identified<Long> {
    private final UserWithoutRoles user;
    private final String body;
    private final Timestamp createdAt;

    /**
     * @param id        The identifier of the user created content.
     * @param user    The user that created the content.
     * @param body      The body of the content.
     * @param createdAt The creation date of the content.
     */
    public UserContent(final long id, final UserWithoutRoles user, final String body, final Timestamp createdAt) {
        super(id);

        this.user = user;
        this.body = body;
        this.createdAt = createdAt;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public UserWithoutRoles getUser() {
        return user;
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserContent other))
            return false;

        return Objects.equals(user, other.getUser()) &&
                Objects.equals(body, other.getBody()) &&
                Objects.equals(createdAt, other.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), user, body, createdAt);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, user=%s]", getClass().getSimpleName(), getId().toString(), user.getUsername());
    }
}
