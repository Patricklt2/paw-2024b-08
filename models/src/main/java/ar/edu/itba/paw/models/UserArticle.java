package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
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
 * Represents an article.
 */
@Entity
@Table(name = "articles_view")
public class UserArticle extends UserContent {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "articles_id_seq")
    @SequenceGenerator(sequenceName = "articles_id_seq", name = "articles_id_seq", allocationSize = 1)
    private long id;

    @Column(columnDefinition = "VARCHAR(255)", nullable = false)
    private String title;

    @ManyToMany
    @JoinTable(name = "article_tags", joinColumns = @JoinColumn(name = "article_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags;

    @ManyToMany
    @JoinTable(name = "article_attachments", joinColumns = @JoinColumn(name = "article_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
    private Set<Image> attachments;

    @ManyToOne(optional = false)
    @JoinColumn(name = "community_id")
    private Community community;

    @SuppressWarnings("unused")
    UserArticle() {
        // Happy Hibernate noises
    }

    public UserArticle(final User user, final String title, final String body, final Set<Image> attachments,
            final Set<Tag> tags, final Community community) {
        super(user, body);
        this.title = title;
        this.attachments = attachments;
        this.tags = tags;
        this.community = community;
    }

    /**
     * For testing purposes
     *
     * @param user        Test user
     * @param title       Test title
     * @param body        Test body
     * @param attachments Test attachments
     * @param tags        Test tags
     * @param community   Test community
     * @param createdAt   Test date
     * @param isHidden    Test hidden
     */
    public UserArticle(final long id, final User user, final String title, final String body,
            final Set<Image> attachments, final Set<Tag> tags, final Community community, final Date createdAt,
            final boolean isHidden) {
        super(user, body, createdAt, isHidden);
        this.id = id;
        this.title = title;
        this.attachments = attachments;
        this.tags = tags;
        this.community = community;
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    @Override
    public Set<Long> getAttachments() {
        return attachments.stream().map(Image::getId).collect(Collectors.toSet());
    }

    private Set<Image> getImages() {
        return attachments;
    }

    public Community getCommunity() {
        return community;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof UserArticle other))
            return false;

        return Objects.equals(title, other.getTitle()) &&
                Objects.equals(tags, other.getTags()) &&
                Objects.equals(community, other.getCommunity());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUser(), getBody(), getCreatedAt(), getIsHidden(), getId(), title, tags, community);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, title=%s, body=%s, tags=%s, attachments=%s, community=%s]",
                getClass().getSimpleName(), getId(), getUser(), getTitle(), getBody(), getTags(),
                new TreeSet<>(getAttachments()), getCommunity());
    }

    @Entity
    @Table(name = "articles")
    @SuppressWarnings({ "FieldMayBeFinal", "unused" })
    public static class Persistable {
        @Id
        @Column
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "articles_id_seq")
        @SequenceGenerator(sequenceName = "articles_id_seq", name = "articles_id_seq", allocationSize = 1)
        private long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "user_id")
        private User user;

        @Column(columnDefinition = "VARCHAR(255)", nullable = false)
        private String title;

        @Column(nullable = false)
        private String body;

        @ManyToMany
        @JoinTable(name = "article_tags", joinColumns = @JoinColumn(name = "article_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
        private Set<Tag> tags;

        @ManyToMany
        @JoinTable(name = "article_attachments", joinColumns = @JoinColumn(name = "article_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
        private Set<Image> attachments;

        @ManyToOne(optional = false)
        @JoinColumn(name = "community_id", referencedColumnName = "id")
        private Community community;

        Persistable() {
            // Happy Hibernate noises
        }

        Persistable(final long id, final User user, final String title, final String body, final Set<Tag> tags,
                final Set<Image> attachments, final Community community) {
            this.id = id;
            this.user = user;
            this.title = title;
            this.body = body;
            this.tags = tags;
            this.attachments = attachments;
            this.community = community;
        }

        public long getId() {
            return id;
        }
    }

    /**
     * Generate a persist() compatible object for UserAnswer
     *
     * @return the persistable object
     */
    public Persistable getPersistable() {
        return new Persistable(getId(), getUser(), getTitle(), getBody(), getTags(), getImages(), getCommunity());
    }
}
