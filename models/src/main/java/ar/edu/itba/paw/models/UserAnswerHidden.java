package ar.edu.itba.paw.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/**
 * Represents a hidden answer entry.
 */
@Entity
@Table(name = "answer_hidden")
public class UserAnswerHidden {
    @Id
    @SuppressWarnings("unused")
    private long id;

    @MapsId
    @OneToOne
    @PrimaryKeyJoinColumn(name = "answer_id")
    private UserAnswer answer;

    @SuppressWarnings("unused")
    UserAnswerHidden() {
        // Happy Hibernate noises
    }

    public UserAnswerHidden(final UserAnswer answer) {
        this.answer = answer;
    }

    /**
     * For testing purposes
     *
     * @param id        Test id
     * @param answer    Test answer
     */
    public UserAnswerHidden(final long id, final UserAnswer answer) {
        this.id = id;
        this.answer = answer;
    }

    public UserAnswer getAnswer() {
        return answer;
    }
}
