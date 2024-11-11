package ar.edu.itba.paw.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/**
 * Represents a hidden thread entry.
 */
@Entity
@Table(name = "thread_closed")
public class UserThreadClosed {
    @Id
    @SuppressWarnings("unused")
    private long id;

    @MapsId
    @OneToOne
    @PrimaryKeyJoinColumn(name = "thread_id")
    private UserThread thread;

    @SuppressWarnings("unused")
    UserThreadClosed() {
        // Happy Hibernate noises
    }

    public UserThreadClosed(final UserThread thread) {
        this.thread = thread;
    }

    /**
     * For testing purposes
     *
     * @param id            Test id
     * @param thread        Test Thread
     */
    public UserThreadClosed(final long id, final UserThread thread) {
        this.id = id;
        this.thread = thread;
    }

    public UserThread getThread() {
        return thread;
    }
}
