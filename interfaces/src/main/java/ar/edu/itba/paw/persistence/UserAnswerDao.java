package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserAnswerDao {
    /**
     * Marks the answer as correct
     *
     * @param answer The answer to mark as correct.
     * @throws InvalidEntryException If an answer is already marked as correct.
     */
    void markCorrect(final UserAnswer answer);
}
