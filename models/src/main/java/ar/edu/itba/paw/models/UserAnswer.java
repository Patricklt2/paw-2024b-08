package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents an answer to a thread.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "answers_view")
public class UserAnswer extends UserContent {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answers_id_seq")
    @SequenceGenerator(sequenceName = "answers_id_seq", name = "answers_id_seq", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "thread_id")
    private UserThread thread;

    @ManyToMany
    @JoinTable(name = "answer_attachments", joinColumns = @JoinColumn(name = "answer_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
    private Set<Image> attachments;

    @Column
    private long level;

    @Column(name = "replies_count", insertable = false, updatable = false)
    private long replyCount;

    @Column(name = "votes_count", insertable = false, updatable = false)
    private long votesCount;

    @ManyToMany
    @JoinTable(name = "answer_upvotes", joinColumns = @JoinColumn(name = "answer_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @SuppressWarnings("FieldMayBeFinal")
    private Set<User> upvotes = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    private UserAnswer parent;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "answer_replies", joinColumns = @JoinColumn(name = "parent_id"), inverseJoinColumns = @JoinColumn(name = "reply_id"))
    private Set<UserAnswer> replies = new HashSet<>();

    /**
     * @param user        The user that created the answer.
     * @param thread      The thread that the answer belongs to.
     * @param body        The body of the answer.
     * @param attachments The attachments of the answer.
     */
    public UserAnswer(final User user, final UserThread thread, final String body, final Set<Image> attachments) {
        super(user, body);
        this.thread = thread;
        this.attachments = attachments;
        this.level = 0;
    }

    /**
     * @param user        The user that created the answer.
     * @param parent      The answer that the answer is a reply to.
     * @param body        The body of the answer.
     * @param attachments The attachments of the answer.
     */
    public UserAnswer(final User user, final UserAnswer parent, final String body, final Set<Image> attachments) {
        this(user, parent.getThread(), body, attachments);
        this.parent = parent;
        this.level = parent.getLevel() + 1;
    }

    /**
     * For testing purposes
     *
     * @param id          Test id
     * @param user        Test user
     * @param thread      Test thread
     * @param parent      Test parent
     * @param body        Test body
     * @param attachments Test attachments
     * @param level       Test level
     * @param votesCount  Test count
     * @param upvotes     Test votes
     * @param replies     Test replies
     * @param createdAt   Test date
     * @param isHidden    Test hidden
     */
    public UserAnswer(final long id, final User user, final UserThread thread, final UserAnswer parent,
            final String body, final Set<Image> attachments, final long level, final long votesCount,
            final Set<User> upvotes, final Set<UserAnswer> replies, final Date createdAt, final boolean isHidden) {
        super(user, body, createdAt, isHidden);
        this.id = id;
        this.thread = thread;
        this.level = level;
        this.votesCount = votesCount;
        this.upvotes = upvotes;
        this.replies = replies;
        this.parent = parent;
        this.attachments = attachments;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The identifier of the thread that the answer belongs to.
     */
    public UserThread getThread() {
        return thread;
    }

    @Override
    public Set<Long> getAttachments() {
        return attachments.stream().map(Image::getId).collect(Collectors.toSet());
    }

    private Set<Image> getImages() {
        return attachments;
    }

    /**
     * @return The level of the answer.
     */
    public long getLevel() {
        return level;
    }

    /**
     * @return The parent answer that this answer is a reply to.
     */
    public UserAnswer getParent() {
        return parent;
    }

    /**
     * @return The votes count of the answer.
     */
    public Long getVotesCount() {
        return votesCount;
    }

    /**
     * @return The users that upvoted the answer.
     */
    public Set<User> getUpvotes() {
        return upvotes;
    }

    /**
     * @return The replies count of the answer.
     */
    public long getReplyCount() {return replyCount; }

    /**
     * @implNote The method increments the votes count if applicable.
     * @param upvoter The user to add the upvote.
     * @return If the upvote was added.
     */
    public boolean addUpvote(final User upvoter) {
        return upvotes.add(upvoter) ? votesCount++ > -1 : false;
    }

    /**
     * @implNote The method decrements the votes count if applicable.
     * @param upvoternt The user to remove the upvote.
     * @return If the upvote was removed.
     */
    public boolean removeUpvote(final User upvoternt) {
        return upvotes.remove(upvoternt) ? votesCount-- > -1 : false;
    }

    /**
     * @return The immediate replies to the answer.
     */
    public Set<UserAnswer> getReplies() {
        return replies;
    }

    /**
     * @param reply The reply to add.
     * @return The answer itself.
     */
    public UserAnswer addReply(final UserAnswer reply) {
        replies.add(reply);
        return this;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserAnswer other))
            return false;

        return Objects.equals(thread, other.getThread()) &&
                Objects.equals(votesCount, other.getVotesCount()) &&
                Objects.equals(level, other.getLevel());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUser(), getBody(), getCreatedAt(), getIsHidden(), getId(), getAttachments(), thread,
                votesCount, level);
    }

    @Override
    public String toString() {
        final Long p = Objects.requireNonNullElse(getThread(), new UserThread()).getId();
        final int r = Objects.requireNonNullElse(getReplies(), new HashSet<Objects>()).size();

        return String.format(
                "%s[id=%d, user=%s, threadId=%d, attachments=%s, body_hash=%s, votesCount=%s, hidden=%b, level=%d, repliesCount=%d]",
                getClass().getSimpleName(), getId(), getUser(), p, getAttachments(),
                getBody().hashCode(), getVotesCount(), getIsHidden(), getLevel(), r);
    }

    @Entity
    @Table(name = "answers")
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    @SuppressWarnings({ "FieldMayBeFinal", "unused" })
    public static class Persistable {
        @Id
        @Column
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answers_id_seq")
        @SequenceGenerator(sequenceName = "answers_id_seq", name = "answers_id_seq", allocationSize = 1)
        private long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "user_id")
        private User user;

        @ManyToOne(optional = false)
        @JoinColumn(name = "thread_id")
        private UserThread thread;

        @Column(nullable = false)
        private String body;

        @Column
        private long level;

        @ManyToMany
        @JoinTable(name = "answer_attachments", joinColumns = @JoinColumn(name = "answer_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
        private Set<Image> attachments;

        @ManyToMany
        @JoinTable(name = "answer_upvotes", joinColumns = @JoinColumn(name = "answer_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
        private Set<User> upvotes;

        @OneToMany(fetch = FetchType.LAZY)
        @JoinTable(name = "answer_replies", joinColumns = @JoinColumn(name = "parent_id"), inverseJoinColumns = @JoinColumn(name = "reply_id"))
        private Set<UserAnswer> replies;

        Persistable(final long id, final User user, final UserThread userThread, final String body, final long level,
                final Set<Image> attachments, final Set<User> upvotes, final Set<UserAnswer> replies) {
            this.id = id;
            this.user = user;
            this.thread = userThread;
            this.body = body;
            this.level = level;
            this.attachments = attachments;
            this.upvotes = upvotes;
            this.replies = replies;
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
        return new Persistable(getId(), getUser(), getThread(), getBody(), getLevel(), getImages(), getUpvotes(),
                getReplies());
    }
}
