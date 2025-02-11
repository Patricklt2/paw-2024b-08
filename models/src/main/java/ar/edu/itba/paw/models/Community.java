package ar.edu.itba.paw.models;

import javax.persistence.*;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Represents a community.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "communities_view")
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
    @JoinColumn(name = "image_id")
    private Image communityPicture;

    @Column(columnDefinition = "VARCHAR(255)", unique = true, updatable = false)
    private String community;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private Date createdAt;

    @Column(name = "is_closed", nullable = false)
    private boolean isClosed;

    @Column(name = "follower_count", nullable = false, insertable = false)
    private long followerCount;

    @Column(name = "thread_count", nullable = false, insertable = false)
    private long threadCount;

    @Column(name = "article_count", nullable = false, insertable = false)
    private long articleCount;

    @ManyToMany
    @JoinTable(name = "community_tags", joinColumns = @JoinColumn(name = "community_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags;

    /**
     * @param creator          The user that created the community.
     * @param communityPicture The picture of the community.
     * @param community        The name of the community.
     */
    public Community(User creator, Image communityPicture, String community, Set<Tag> tags, String description) {
        this.creator = creator;
        this.communityPicture = communityPicture;
        this.community = community;
        this.tags = tags;
        this.description = description;
    }

    /**
     * For testing purposes
     *
     * @param id               Test id
     * @param creator          Test creator
     * @param communityPicture Test pic
     * @param community        Test name
     * @param tags             Test tags
     * @param description      Test description
     * @param createdAt        Test date
     * @param isClosed         Test closed
     * @param followerCount    Test followers
     * @param threadCount      Test threads
     * @param articleCount     Test article count
     */
    public Community(long id, User creator, Image communityPicture, String community, Set<Tag> tags,
            String description, Date createdAt, boolean isClosed, long followerCount, long threadCount,
            long articleCount) {
        this.id = id;
        this.creator = creator;
        this.communityPicture = communityPicture;
        this.community = community;
        this.tags = tags;
        this.description = description;
        this.createdAt = createdAt;
        this.isClosed = isClosed;
        this.followerCount = followerCount;
        this.threadCount = threadCount;
        this.articleCount = articleCount;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The creator of the community.
     */
    public User getCreator() {
        return creator;
    }

    /**
     * @return The community picture.
     */
    public Long getCommunityPicture() {
        return communityPicture != null ? communityPicture.getId() : null;
    }

    /**
     * @return The community Image.
     */
    public Image getCommunityImage() {
        return communityPicture;
    }

    /**
     * @return The name of the community.
     */
    public String getCommunity() {
        return community;
    }

    /**
     * @return The description of the community.
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return The creation date of the community.
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @return The follower count of the community
     */
    public long getFollowerCount() {
        return followerCount;
    }

    /**
     * @return The article count of the community
     */
    public long getArticleCount() {
        return articleCount;
    }

    /**
     * @return The thread count of the community
     */
    public long getPostsCount() {
        return threadCount;
    }

    /**
     * @return If the community is closed or not.
     */
    public boolean getIsClosed() {
        return isClosed;
    }

    public boolean isClosed() {
        return getIsClosed();
    }

    /**
     * @return The associated tags.
     */
    public Set<Tag> getTags() {
        return tags;
    }

    @Override
    public String toString() {
        return String.format(
                "%s[id=%d, community=%s, description=%s, creator=%s, profilePicture=%d, tags=%s, closed=%s]",
                getClass().getSimpleName(), getId(), getCommunity(), getDescription(), getCreator(),
                getCommunityPicture(), new TreeSet<>(getTags()), getIsClosed());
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
                Objects.equals(description, other.getDescription()) &&
                Objects.equals(isClosed, other.getIsClosed()) &&
                Objects.equals(communityPicture.getId(), other.getCommunityPicture()) &&
                Objects.equals(tags, other.getTags()) &&
                Objects.equals(createdAt, other.getCreatedAt());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, creator, community, description, communityPicture, tags, createdAt, isClosed);
    }

    @Entity
    @Table(name = "communities")
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    @SuppressWarnings({ "FieldMayBeFinal", "unused" })
    public static class Persistable {
        @Id
        @Column
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "communities_id_seq")
        @SequenceGenerator(sequenceName = "communities_id_seq", name = "communities_id_seq", allocationSize = 1)
        private long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "user_id")
        private User creator;

        @ManyToOne(optional = true)
        @JoinColumn(name = "image_id")
        private Image communityPicture;

        @Column(columnDefinition = "VARCHAR(255)", unique = true, updatable = false)
        private String community;

        @Column(columnDefinition = "TEXT", nullable = false)
        private String description;

        @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
        private Date createdAt;

        @Column(name = "is_closed", nullable = false)
        private boolean isClosed;

        @ManyToMany
        @JoinTable(name = "community_tags", joinColumns = @JoinColumn(name = "community_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
        private Set<Tag> tags;

        Persistable(long id, User creator, Image communityPicture, String community, Set<Tag> tags, String description,
                boolean isClosed) {
            this.id = id;
            this.creator = creator;
            this.communityPicture = communityPicture;
            this.community = community;
            this.tags = tags;
            this.description = description;
            this.isClosed = isClosed;
        }

        public long getId() {
            return id;
        }

        /**
         * @param communityPicture The new community picture of the community.
         * @return This community.
         */
        public Community.Persistable setCommunityPicture(final Image communityPicture) {
            this.communityPicture = communityPicture;
            return this;
        }

        /**
         * Opens community
         *
         * @return This community.
         */
        public Community.Persistable open() {
            this.isClosed = false;
            return this;
        }

        /**
         * Closes community
         *
         * @return This community.
         */
        public Community.Persistable close() {
            this.isClosed = true;
            return this;
        }
    }

    /**
     * Generate a persist() compatible object for UserAnswer
     *
     * @return the persistable object
     */
    public Community.Persistable getPersistable() {
        return new Community.Persistable(getId(), getCreator(), getCommunityImage(),
                getCommunity(), getTags(), getDescription(), getIsClosed());
    }
}
