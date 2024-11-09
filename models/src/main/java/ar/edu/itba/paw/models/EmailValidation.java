package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.Objects;

import javax.persistence.*;

/**
 * Represents the email validation scheme
 */
@Entity
@Table(name = "email_validation")
public class EmailValidation {
    @Id
    @Column(name = "user_id", updatable = false)
    private long userId;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true, nullable = false)
    private String token;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Date createdAt;

    @SuppressWarnings("unused")
    EmailValidation() {
        // Happy Hibernate noises
    }

    /**
     * @param user    The identifier of the user to validate.
     * @param token     The token that will be used to validate the user.
     */
    public EmailValidation(User user, String token) {
        this.user = user;
        this.token = token;
    }

    /**
     * For testing purposes
     *
     * @param userId        Test uid
     * @param user          Test user
     * @param token         Test token
     * @param createdAt     Test creation date
     */
    public EmailValidation(long userId, User user, String token, Date createdAt) {
        this.userId = userId;
        this.user = user;
        this.token = token;
        this.createdAt = createdAt;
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
    public Date getCreatedAt() {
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
