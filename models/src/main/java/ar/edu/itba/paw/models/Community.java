package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;
import java.util.Set;


/**
 * Represents a community.
 */
@Entity
@Table(name = "communities")
public class Community implements Identified<Long> {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "communities_id_seq")
    @SequenceGenerator(sequenceName = "communities_id_seq", name = "communities_id_seq", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User creator;

    @ManyToOne(optional = true)
    @JoinColumn(name = "image_id", insertable = false)
    private Image communityPicture;

    @Column(columnDefinition = "VARCHAR(255)", unique = true, updatable = false)
    private String community;

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false )
    private Date createdAt;

    @ManyToMany
    @JoinTable(name = "community_tags", joinColumns = @JoinColumn(name = "community_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags;

    @OneToMany(mappedBy = "community")
    private Set<UserThread> threads;

    @ManyToMany
    @JoinTable(name = "community_users", joinColumns = @JoinColumn(name = "community_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> users;

    Community() {
        // Happy Hibernate noises
    }

    /**
     * @param creator                   The user that created the community.
     * @param communityPicture          The picture of the community.
     * @param community                 The name of the community.
     */
    public Community(User creator, Image communityPicture, String community, Set<Tag> tags) {
        this.creator = creator;
        this.communityPicture = communityPicture;
        this.community = community;
        this.tags = tags;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The creator of the community.
     */
    public User getCreator() { return creator; }

    /**
     * @return The community picture.
     */
    public Long getCommunityPicture() { return communityPicture != null ? communityPicture.getId() : null; }

    /**
     * @return The name of the community.
     */
    public String getCommunity() { return community; }

    /**
     * @return The creation date of the community.
     */
    public Date getCreatedAt() { return createdAt; }

    /**
     * @return The associated tags.
     */
    public Set<Tag> getTags() { return tags; }

    /**
     * @return The community threads.
     */
    public Set<UserThread> getThreads() { return threads; }

    /**
     * @return The community users.
     */
    public Set<User> getUsers() { return users; }

    /**
     * @param user The user to add to the community.
     * @return If the user was added.
     */
    public boolean addUser(final User user) { return users.add(user); }

    /**
     * @param communityPicture The new community picture of the community.
     * @return This community.
     */
    public Community setCommunityPicture(final Image communityPicture) {
        this.communityPicture = communityPicture;
        return this;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, community=%s, creator=%s, profilePicture=%d, tags=%s, communityThreads=%s]",
                getClass().getSimpleName(), getId(), getCommunity(), getCreator(), getCommunityPicture(), getTags(), getThreads());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Community other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(creator, other.getCreator()) &&
                Objects.equals(community, other.getCommunity()) &&
                Objects.equals(communityPicture.getId(), other.getCommunityPicture()) &&
                Objects.equals(tags, other.getTags()) &&
                Objects.equals(threads, other.getThreads()) &&
                Objects.equals(users, other.getUsers()) &&
                Objects.equals(createdAt, other.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, creator, community, communityPicture, tags, threads, users, createdAt);
    }
}
