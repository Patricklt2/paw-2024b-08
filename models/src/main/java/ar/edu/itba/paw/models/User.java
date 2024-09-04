package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Objects;

/**
 * Represents a user.
 */
public class User extends Identified<Long> {
    private final String email;

    private List<Roles> roles;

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

    /**
     * @param roles The user's roles.
     * @throws IllegalStateException    If the roles are already set.
     * @throws IllegalArgumentException If the roles are null.
     */
    public void setRoles(final List<Roles> roles) {
        if (this.roles != null) {
            throw new IllegalStateException("Roles is already set");
        }

        if (roles == null) {
            throw new IllegalArgumentException("Roles cannot be null");
        }

        this.roles = roles;
    }

    /**
     * @return The user's roles.
     * @throws IllegalStateException If the roles are not set.
     */
    public List<Roles> getRoles() {
        if (roles == null) {
            throw new IllegalStateException("Roles not set");
        }

        return roles;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof User other))
            return false;

        return Objects.equals(email, other.getEmail()) && Objects.equals(roles, other.getRoles());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), email, roles);
    }
}
