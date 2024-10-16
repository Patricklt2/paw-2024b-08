package ar.edu.itba.paw.models;

import java.util.Objects;
import java.util.Set;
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
            final Set<Tag> tags) {
        super(user, body);
        this.title = title;
        this.attachments = attachments;
        this.tags = tags;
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

    /**
     * @return The correct answer to the thread, or null if there
     *         is no correct answer.
     */
    public UserAnswer getCorrect() {
        return correct;
    }

    /**
     * @param correct The correct answer to the thread.
     * @return This thread.
     */
    public UserThread setCorrect(final UserAnswer correct) {
        this.correct = correct;
        return this;
    }

    /**
     * @return The username of the owner of the thread.
     */
    public String getOwner() {
        return getUser().getUsername();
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
                getTags(), getAttachments(), getIsHidden());
    }

    @Entity
    @Table(name = "threads")
    @SuppressWarnings({ "FieldMayBeFinal", "unused" })
    public class Persistable {
        @Id
        @Column
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "threads_id_seq")
        @SequenceGenerator(sequenceName = "threads_id_seq", name = "threads_id_seq", allocationSize = 1)
        private long id = getId();

        @ManyToOne(optional = false)
        @JoinColumn(name = "user_id")
        private User user = getUser();

        @Column(columnDefinition = "VARCHAR(255)", nullable = false)
        private String title = getTitle();

        @Column(nullable = false)
        private String body = getBody();

        @ManyToMany
        @JoinTable(name = "thread_tags", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
        private Set<Tag> tags = getTags();

        @ManyToMany
        @JoinTable(name = "thread_attachments", joinColumns = @JoinColumn(name = "thread_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
        private Set<Image> attachments = getImages();

        Persistable() {
            // Happy Hibernate noises
        }

        /**
         * The method only changes the parent's ids to the persisted one.
         *
         * @return The details object.
         */
        public UserThread afterPersist() {
            UserThread details = UserThread.this;
            details.id = id;
            return details;
        }
    }

    /**
     * Generate a persist() compatible object for UserAnswer
     *
     * @return the persistable object
     */
    public Persistable getPersistable() {
        return new Persistable();
    }
}
