package ar.edu.itba.paw.models;

import java.util.List;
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
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 * Represents an answer to a thread.
 */
@Entity
@Table(name = "answers_view")
public class UserAnswer extends UserContent {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answers_id_seq")
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "thread_id")
    private UserThread thread;

    @ManyToMany
    @JoinTable(name = "answer_attachments", joinColumns = @JoinColumn(name = "answer_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
    private List<Long> attachments;

    @Column
    private long level;

    @Column(name = "votes_count", insertable = false, updatable = false)
    private long votesCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    private UserAnswer parent;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "answer_replies", joinColumns = @JoinColumn(name = "parent_id"), inverseJoinColumns = @JoinColumn(name = "reply_id"))
    private List<UserAnswer> replies;

    @SuppressWarnings("unused")
    UserAnswer() {
        // Happy Hibernate noises
    }

    /**
     * @param user        The user that created the answer.
     * @param thread      The thread that the answer belongs to.
     * @param body        The body of the answer.
     * @param attachments The attachments of the answer.
     */
    public UserAnswer(final User user, final UserThread thread, final String body, final List<Long> attachments) {
        super(user, body);
        this.thread = thread;
        this.attachments = attachments;
        this.level = 0;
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
    public List<Long> getAttachments() {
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
     * @return The immediate replies to the answer.
     */
    public List<UserAnswer> getReplies() {
        return replies;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof UserAnswer other))
            return false;

        return Objects.equals(thread, other.getThread()) &&
                Objects.equals(votesCount, other.getVotesCount()) &&
                Objects.equals(level, other.getLevel()) &&
                Objects.equals(replies, other.getReplies());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUser(), getBody(), getCreatedAt(), getIsHidden(), id, thread, attachments, votesCount,
                level, replies);
    }

    @Override
    public String toString() {
        return String.format(
                "%s[id=%d, user=%s, thread=%d, attachments=%s, body_hash=%s, votesCount=%s, hidden=%b, level=%d, hasReplies=%b]",
                getClass().getSimpleName(), getId(), getUser(), getThread(), getAttachments(), getBody().hashCode(),
                getVotesCount(), getIsHidden(), getLevel(), getReplies());
    }
}
