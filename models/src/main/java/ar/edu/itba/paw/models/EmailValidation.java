package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

/**
 * Represents the email validation scheme
 */
public class EmailValidation extends Identified<Long> {

    private final String token;
    private final Timestamp createdAt;

    /**
     * @param id        The identifier of the user to validate.
     * @param token     The token that will be used to validate the user.
     * @param createdAt The creation timestamp of the validation token.
     */
    public EmailValidation(long id, String token, Timestamp createdAt) {
        super(id);
        this.token = token;
        this.createdAt = createdAt;
    }

    /**
     *
     * @return The token of the email validation.
     */
    public String getToken() {
        return token;
    }

    /**
     *
     * @return The timestamp of the creation of the email validation.
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof EmailValidation other))
            return false;

        return Objects.equals(token, other.getToken()) &&
                Objects.equals(createdAt, other.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.getId(), token, createdAt);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, token=%s]", getClass().getSimpleName(), getId(), getToken());
    }
}
