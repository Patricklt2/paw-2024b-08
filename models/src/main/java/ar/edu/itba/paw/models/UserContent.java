package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;

/**
 * Represents a user created content with a {@code userId}, {@code body} and
 * {@code createdAt} timestamp, with support for {@code isHidden}.
 */
@MappedSuperclass
public abstract class UserContent implements Identified<Long>, WithAttachments {
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String body;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Timestamp createdAt;

    @Column(name = "is_hidden", nullable = false, insertable = false, updatable = false)
    private boolean isHidden;

    @SuppressWarnings("unused")
    UserContent() {
        // Happy Hibernate noises
    }

    /**
     * @param user The user that created the content.
     * @param body The body of the content.
     */
    public UserContent(User user, String body) {
        this.user = user;
        this.body = body;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public User getUser() {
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

    /**
     * @return Whether the content should be shown or not.
     */
    public boolean getIsHidden() {
        return isHidden;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof UserContent other))
            return false;

        return Objects.equals(this.getId(), other.getId()) &&
                Objects.equals(this.getAttachments(), other.getAttachments()) &&
                Objects.equals(user, other.getUser()) &&
                Objects.equals(body, other.getBody()) &&
                Objects.equals(createdAt, other.getCreatedAt()) &&
                Objects.equals(isHidden, other.getIsHidden());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getAttachments(), user, body, createdAt, isHidden);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, body_hash=%s]", getClass().getSimpleName(), getId(), getUser(),
                getBody().hashCode());
    }
}
