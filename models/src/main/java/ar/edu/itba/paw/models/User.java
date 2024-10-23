package ar.edu.itba.paw.models;

import java.util.Set;
import java.util.HashSet;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * Represents a user.
 */
@Entity
@Table(name = "users")
public class User implements Identified<Long> {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_seq")
    @SequenceGenerator(sequenceName = "users_id_seq", name = "users_id_seq", allocationSize = 1)
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(255)")
    private String email;

    @Column(nullable = false, columnDefinition = "VARCHAR(255)")
    private String password;

    @ManyToOne(optional = true)
    @JoinColumn(name = "image_id", insertable = false)
    private Image profilePicture;

    @ManyToMany
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Roles> roles;

    @ManyToMany(mappedBy = "upvotes", fetch = FetchType.LAZY)
    @SuppressWarnings("unused")
    // Maybe later you might be useful
    private Set<UserAnswer> upvoted;

    @SuppressWarnings("unused")
    User() {
        // Happy Hibernate noises
    }

    /**
     * @param email    The email of the user.
     * @param password The password of the user.
     * @param roles    The roles of the user.
     */
    public User(final String email, final String password, final Set<Roles> roles) {
        this.email = email;
        this.password = password;
        this.roles = roles;
    }

    /**
     * @param email    The email of the user.
     * @param password The password of the user.
     */
    public User(final String email, final String password) {
        this(email, password, new HashSet<>());
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The email of the user.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @apiNote Since it doesn't start with {@code get}, JSP can't access this
     *          method :]
     * @return The password of the user.
     */
    public String password() {
        return password;
    }

    /**
     * @return The profile picture of the user.
     */
    public Long getProfilePicture() {
        return profilePicture != null ? profilePicture.getId() : null;
    }

    /**
     * @param profilePicture The new profile picture of the user.
     * @return This user.
     */
    public User setProfilePicture(final Image profilePicture) {
        this.profilePicture = profilePicture;
        return this;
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
     * @return The user's roles.
     */
    public Set<Roles> getRoles() {
        return roles;
    }

    /**
     * @param role The role to add to the user.
     * @return If the role was added.
     */
    public boolean addRole(final Roles role) {
        return roles.add(role);
    }

    /**
     * @param role The role to remove from the user.
     * @return If the role was removed.
     */
    public boolean removeRole(final Roles role) {
        return roles.remove(role);
    }

    public boolean isUser() {
        return roles.contains(Roles.Type.USER.get());
    }

    public boolean isAdmin() {
        return roles.contains(Roles.Type.ADMIN.get());
    }

    public boolean isBlocked() {
        return roles.contains(Roles.Type.BLOCKED.get());
    }

    public boolean isRootAdmin() {
        return roles.contains(Roles.Type.ROOT_ADMIN.get());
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

        if (!(obj instanceof User other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(email, other.getEmail()) &&
                Objects.equals(profilePicture.getId(), other.getProfilePicture()) &&
                Objects.equals(roles, other.getRoles());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email, profilePicture, roles);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, email=%s, profilePicture=%d, roles=%s]", getClass().getSimpleName(), getId(),
                getEmail(), getProfilePicture(), getRoles());
    }
}
