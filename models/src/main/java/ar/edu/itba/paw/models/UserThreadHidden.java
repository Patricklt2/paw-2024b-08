package ar.edu.itba.paw.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents a hidden thread entry.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "thread_hidden")
public class UserThreadHidden {
    @Id
    @SuppressWarnings("unused")
    private long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "thread_id")
    private UserThread thread;

    public UserThreadHidden(final UserThread thread) {
        this.thread = thread;
    }

    /**
     * For testing purposes
     *
     * @param id     Test id
     * @param thread Test thread
     */
    public UserThreadHidden(final long id, final UserThread thread) {
        this.id = id;
        this.thread = thread;
    }

    public UserThread getThread() {
        return thread;
    }
}
