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
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * Represents a thread.
 */
@Entity
@Table(name = "threads_view")
public class UserThread extends UserContent {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "threads_id_seq")
    @SequenceGenerator(sequenceName = "threads_id_seq", name = "threads_id_seq", allocationSize = 1)
    private long id;

    @Column(columnDefinition = "VARCHAR(255)", nullable = false)
    private String title;

    @ManyToMany
    @JoinTable(name = "thread_attachments", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
    private Set<Image> attachments;

    @OneToOne
    @JoinColumn(name = "correct", insertable = false)
    private UserAnswer correct;

    @Column(name = "answer_count", insertable = false, updatable = false)
    private long answerCount;

    @Column(name = "is_closed", insertable = false, updatable = false)
    private boolean isClosed;

    @ManyToMany
    @JoinTable(name = "thread_tags", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags;

    @ManyToOne(optional = true)
    @JoinColumn(name = "community_id", referencedColumnName = "id")
    private Community community;

    @Column(name = "popularity", insertable = false, updatable = false)
    @SuppressWarnings("unused")
    private long popularity;

    @SuppressWarnings("unused")
    UserThread() {
        // Happy Hibernate noises
    }

    /**
     * @param user        The user that created the thread.
     * @param title       The title of the thread.
     * @param body        The body of the thread.
     * @param attachments The attachments of the thread.
     * @param tags        The tags of the thread.
     */
    public UserThread(final User user, final String title, final String body, final Set<Image> attachments,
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
     * @param id          Test id
     * @param user        Test user
     * @param title       Test title
     * @param body        Test body
     * @param attachments Test attachments
     * @param tags        Test tags
     * @param community   Test community
     * @param correct     Test correct
     * @param answerCount Test count
     * @param isClosed    Test closed
     * @param createdAt   Test date
     * @param isHidden    Test hidden
     * @param popularity  Test popularity
     */
    public UserThread(final long id, final User user, final String title, final String body,
            final Set<Image> attachments, final Set<Tag> tags, final Community community, final UserAnswer correct,
            final long answerCount, final boolean isClosed, final Date createdAt, final boolean isHidden,
            final long popularity) {
        super(user, body, createdAt, isHidden);
        this.id = id;
        this.title = title;
        this.attachments = attachments;
        this.tags = tags;
        this.community = community;
        this.correct = correct;
        this.answerCount = answerCount;
        this.isClosed = isClosed;
        this.popularity = popularity;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The title of the thread.
     */
    public String getTitle() {
        return title;
    }

    @Override
    public Set<Long> getAttachments() {
        return attachments.stream().map(Image::getId).collect(Collectors.toSet());
    }

    private Set<Image> getImages() {
        return attachments;
    }

    /**
     * @return The amount of answers in the Thread.
     */
    public long getAnswerCount() {
        return answerCount;
    }

    /**
     * @return True if the thread is Closed, False if it isn't.
     */
    public boolean getIsClosed() {
        return isClosed;
    }

    public boolean isClosed() {
        return getIsClosed();
    }

    /**
     * @return The correct answer to the thread, or null if there
     *         is no correct answer.
     */
    public UserAnswer getCorrect() {
        return correct;
    }

    /**
     * @param correct The correct answer to the thread.
     */
    public void setCorrect(final UserAnswer correct) {
        this.correct = correct;
    }

    /**
     * @return The community of the thread.
     */
    public Community getCommunity() {
        return community;
    }

    /**
     * @return The tags of the thread.
     */
    public Set<Tag> getTags() {
        return tags;
    }

    /**
     * @implNote To prevent infinite recursion, this method only compares the
     *           id of the correct answer.
     */
    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserThread other))
            return false;

        final Long c = Objects.requireNonNullElse(correct, new UserAnswer()).getId();
        final Long oc = Objects.requireNonNullElse(other.getCorrect(), new UserAnswer()).getId();

        return Objects.equals(title, other.getTitle()) &&
                Objects.equals(c, oc) &&
                Objects.equals(tags, other.getTags());
    }

    @Override
    public int hashCode() {
        final Long c = Objects.requireNonNullElse(getCorrect(), new UserAnswer()).getId();
        return Objects.hash(getUser(), getBody(), getCreatedAt(), getIsHidden(), getId(), title, c, tags);
    }

    @Override
    public String toString() {
        final Long c = Objects.requireNonNullElse(getCorrect(), new UserAnswer()).getId();
        return String.format(
                "%s[id=%d, title=%s, body_hash=%s, user=%s, correctId=%d, closed=%b, tags=%s, attachments=%s, hidden=%b]",
                getClass().getSimpleName(), getId(), getTitle(), getBody().hashCode(), getUser(), c, getIsClosed(),
                getTags(), new TreeSet<>(getAttachments()), getIsHidden());
    }

    @Entity
    @Table(name = "threads")
    @SuppressWarnings({ "FieldMayBeFinal", "unused" })
    public static class Persistable {
        @Id
        @Column
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "threads_id_seq")
        @SequenceGenerator(sequenceName = "threads_id_seq", name = "threads_id_seq", allocationSize = 1)
        private long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "user_id")
        private User user;

        @Column(columnDefinition = "VARCHAR(255)", nullable = false)
        private String title;

        @Column(nullable = false)
        private String body;

        @ManyToMany
        @JoinTable(name = "thread_tags", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
        private Set<Tag> tags;

        @OneToOne
        @JoinColumn(name = "correct", insertable = false)
        private UserAnswer correct;

        @ManyToMany
        @JoinTable(name = "thread_attachments", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
        private Set<Image> attachments;

        @ManyToOne(optional = true)
        @JoinColumn(name = "community_id", referencedColumnName = "id")
        private Community community;

        Persistable() {
            // Happy Hibernate noises
        }

        Persistable(final long id, final User user, final String title, final String body, final Set<Tag> tags,
                final Set<Image> attachments,
                final UserAnswer correct, final Community community) {
            this.id = id;
            this.user = user;
            this.title = title;
            this.body = body;
            this.tags = tags;
            this.attachments = attachments;
            this.correct = correct;
            this.community = community;
        }

        public long getId() {
            return id;
        }

        /**
         * @param correct The correct answer to the thread.
         * @return This thread.
         */
        public UserThread.Persistable setCorrect(final UserAnswer correct) {
            this.correct = correct;
            return this;
        }
    }

    /**
     * Generate a persist() compatible object for UserAnswer
     *
     * @return the persistable object
     */
    public Persistable getPersistable() {
        return new Persistable(getId(), getUser(), getTitle(), getBody(), getTags(), getImages(), getCorrect(),
                getCommunity());
    }
}
