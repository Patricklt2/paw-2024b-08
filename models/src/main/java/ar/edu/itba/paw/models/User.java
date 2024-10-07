package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Objects;

/**
 * Represents a user.
 */
public class User extends UserWithoutRoles {
    private List<Roles> roles;

    /**
     * @param id    The identifier of the user.
     * @param email The email of the user.
     */
    public User(final long id, final String email) {
        super(id, email);
    }

    /**
     * @param id    The identifier of the user.
     * @param email The email of the user.
     * @param roles The user's roles.
     */
    public User(final long id, final String email, final List<Roles> roles) {
        super(id, email);
        this.roles = roles;
    }

    public User(final long id, final String email, final List<Roles> roles, final Long profilePicture) {
        super(id, email, profilePicture);
        this.roles = roles;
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

    public boolean isUser() {
        return roles.contains(Roles.USER);
    }

    public boolean isAdmin() {
        return roles.contains(Roles.ADMIN);
    }

    public boolean isBlocked() {
        return roles.contains(Roles.BLOCKED);
    }

    public boolean isRootAdmin() {
        return roles.contains(Roles.ROOT_ADMIN);
    }

    public boolean getIsUser() {
        return isUser();
    }

    public boolean getIsAdmin() {
        return isAdmin();
    }

    public boolean getIsBlocked() {
        return isBlocked();
    }

    public boolean getIsRootAdmin() {
        return isRootAdmin();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof User other))
            return false;

        return Objects.equals(roles, other.getRoles());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getEmail(), roles);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, email=%s, profilePicture=%d, roles=%s]", getClass().getSimpleName(), getId(),
                getEmail(), getProfilePicture(), getRoles());
    }
}
