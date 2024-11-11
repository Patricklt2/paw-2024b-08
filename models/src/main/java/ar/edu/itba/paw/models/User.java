package ar.edu.itba.paw.models;

import java.util.Set;
import java.util.TreeSet;
import java.util.HashSet;
import java.util.Objects;

import javax.persistence.*;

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

    @ManyToOne(optional = false)
    @JoinColumn(name = "language_id")
    private Languages language;

    @ManyToOne(optional = true)
    @JoinColumn(name = "image_id", insertable = false)
    private Image profilePicture;

    @ManyToMany
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Roles> roles;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "community_users", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "community_id"))
    private Set<Community> communities;

    @OneToOne
    @JoinColumn(name = "id", insertable = false, updatable = false)
    private Score score;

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

    /**
     * @param email    The email of the user.
     * @param password The password of the user.
     * @param language The language of the user.
     */
    public User(final String email, final String password, final Languages language) {
        this(email, password);
        this.language = language;
    }

    /**
     * For testing purposes
     *
     * @param id             Test id
     * @param email          Test email
     * @param password       Test passwrd
     * @param roles          Test roles
     * @param profilePicture Test pic
     * @param communities    Test communities
     * @param score          Test score
     * @param upvoted        Test votes
     * @param language       Test language
     */
    public User(final Long id, final String email, final String password, final Set<Roles> roles,
            final Image profilePicture, final Set<Community> communities, final long score, final long position,
            final Set<UserAnswer> upvoted, final Languages language) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.roles = roles;
        this.profilePicture = profilePicture;
        this.communities = communities;
        this.score = new Score(id, score, position);
        this.upvoted = upvoted;
        this.language = language;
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
     * @return The preferred language of the user.
     */
    public Languages getLanguage() {
        return language;
    }

    /**
     * @return The communities the user is a part of.
     */
    public Set<Community> getCommunities() {
        return communities;
    }

    /**
     * @param community The community to check.
     * @return If the user follows a given community.
     */
    public boolean isInCommunity(Community community) {
        return communities.contains(community);
    }

    /**
     * @param community The community to add to the user.
     * @return If the community was added.
     */
    public boolean addCommunity(Community community) {
        return communities.add(community);
    }

    /**
     * @param community The community to remove from the user.
     * @return If the community was removed.
     */
    public boolean removeCommunity(Community community) {
        return communities.remove(community);
    }

    /**
     * @param language The new language of the user.
     * @return This user.
     */
    public User setLanguage(final Languages language) {
        this.language = language;
        return this;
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

    public long getScore() {
        return score.getScore();
    }

    public long getPosition() {
        return score.getPosition();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof User other))
            return false;

        final Long imageId = profilePicture != null ? profilePicture.getId() : null;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(email, other.getEmail()) &&
                Objects.equals(imageId, other.getProfilePicture()) &&
                Objects.equals(roles, other.getRoles()) &&
                Objects.equals(language, other.getLanguage());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email, profilePicture, roles, language);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, email=%s, profilePicture=%d, roles=%s, language=%s]",
                getClass().getSimpleName(), getId(), getEmail(), getProfilePicture(), new TreeSet<>(getRoles()),
                getLanguage());
    }

    @Entity
    @Table(name = "user_scores")
    private static class Score {
        @Id
        @Column(name = "user_id", nullable = false, insertable = false, updatable = false)
        @SuppressWarnings("unused")
        private long userId;

        @Column(nullable = false, insertable = false, updatable = false)
        private long score;

        @Column(nullable = false, insertable = false, updatable = false)
        private long position;

        @SuppressWarnings("unused")
        Score() {
            // Happy Hibernate noises
        }

        /**
         * For testing purposes
         *
         * @param userId   The user id.
         * @param score    The user's score.
         * @param position The user's position.
         */
        Score(final long userId, final long score, final long position) {
            this.userId = userId;
            this.score = score;
            this.position = position;
        }

        public long getScore() {
            return score;
        }

        public long getPosition() {
            return position;
        }
    }
}
