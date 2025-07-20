package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents a user created content with a {@code userId}, {@code body} and
 * {@code createdAt} timestamp, with support for {@code isHidden}.
 */
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public abstract class UserContent implements Identified<Long>, WithAttachments {
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String body;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Date createdAt;

    @Column(name = "is_hidden", nullable = false, insertable = false, updatable = false)
    private boolean isHidden;

    // @Column(nullable = false, insertable = false)
    // private long version;

    /**
     * @param user The user that created the content.
     * @param body The body of the content.
     */
    public UserContent(User user, String body) {
        this.user = user;
        this.body = body;
    }

    /**
     * For testing purposes
     *
     * @param user      Test user
     * @param body      Test body
     * @param createdAt Test date
     * @param isHidden  Test hidden
     */
    public UserContent(User user, String body, Date createdAt, boolean isHidden) {
        this.user = user;
        this.body = body;
        this.createdAt = createdAt;
        this.isHidden = isHidden;
    }

    /**
     * @return The identifier of the user that created the content.
     */
    public User getUser() {
        return user;
    }

    /**
     * @return The username of the owner.
     */
    public String getOwner() {
        return getUser().getUsername();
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
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @return Whether the content should be shown or not.
     */
    public boolean getIsHidden() {
        return isHidden;
    }

    public boolean isHidden() {
        return getIsHidden();
    }

    /**
     * @return The version of the content.
     */
    public long getVersion() {
        // return version;
        return 1; // :]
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
                Objects.equals(isHidden, other.getIsHidden())
        // && Objects.equals(version, other.getVersion())
        ;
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
