package ar.edu.itba.paw.models;

import java.util.Objects;

public class UserWithoutRoles extends Identified<Long> {
    private final String email;
    private final Long profilePicture;

    /**
     * @param id    The identifier of the user.
     * @param email The email of the user.
     */
    public UserWithoutRoles(final long id, final String email) {
        super(id);
        this.email = email;
        this.profilePicture = null;
    }

    /**
     * @param id             The identifier of the user.
     * @param email          The email of the user.
     * @param profilePicture The profile picture of the user (0 defaults to null).
     */
    public UserWithoutRoles(final long id, final String email, final Long profilePicture) {
        super(id);
        this.email = email;
        this.profilePicture = profilePicture != 0 ? profilePicture : null;
    }

    /**
     * @return The email of the user.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @return The profile picture of the user.
     */
    public Long getProfilePicture() {
        return profilePicture;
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
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserWithoutRoles other))
            return false;

        return Objects.equals(email, other.getEmail())
                && Objects.equals(profilePicture, other.getProfilePicture());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), email, profilePicture);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, email=%s, image=%d]", getClass().getSimpleName(), getId(), getEmail(),
                getProfilePicture());
    }
}
