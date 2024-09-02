package ar.edu.itba.paw.models;

import java.util.Objects;

/**
 * Represents a user.
 */
public class User extends Identified<Long> {
    private final String email;

    /**
     * @param id    The identifier of the user.
     * @param email The email of the user.
     */
    public User(final long id, final String email) {
        super(id);
        this.email = email;
    }

    /**
     * @return The email of the user.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Get the username from the email (everything before the {@code @}).
     * 
     * @return The username of the user.
     */
    public String getUsername() {
        final int at = email.indexOf('@');

        if (at < 1) {
            return email;
        }

        return email.substring(0, at);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;
        return this.email.equals(user.email) && Objects.equals(this.getId(), user.getId());
    }
}
