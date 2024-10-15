package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Represents the email validation scheme
 */
@Entity
@Table(name = "email_validation")
public class EmailValidation {
    @Id
    @Column(name = "user_id", insertable = false, updatable = false)
    private long userId;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true, nullable = false)
    private String token;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Timestamp createdAt;

    @SuppressWarnings("unused")
    EmailValidation() {
        // Happy Hibernate noises
    }

    /**
     * @param userId    The identifier of the user to validate.
     * @param token     The token that will be used to validate the user.
     * @param createdAt The creation timestamp of the validation token.
     */
    public EmailValidation(User user, String token) {
        this.user = user;
        this.token = token;
    }

    /**
     * @return The identifier of the user to validate.
     */
    public long getUserId() {
        return userId;
    }

    /**
     * @return The user to validate.
     */
    public User getUser() {
        return user;
    }

    /**
     * @return The token of the email validation.
     */
    public String getToken() {
        return token;
    }

    /**
     * @return The timestamp of the creation of the email validation.
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (!(o instanceof EmailValidation other))
            return false;

        return Objects.equals(userId, other.getUserId()) &&
                Objects.equals(token, other.getToken()) &&
                Objects.equals(createdAt, other.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, token, createdAt);
    }

    @Override
    public String toString() {
        return String.format("%s[userId=%d, token=%s]", getClass().getSimpleName(), getUserId(), getToken());
    }
}
