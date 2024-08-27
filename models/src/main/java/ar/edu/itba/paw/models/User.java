package ar.edu.itba.paw.models;

/**
 * Represents a user.
 */
public class User extends Identified<String> {
    private final String email;

    /**
     * @param id    The identifier of the user.
     * @param email The email of the user.
     */
    public User(final String id, final String email) {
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
}
