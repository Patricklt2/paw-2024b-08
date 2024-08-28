package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.UserAnswer;

public interface UserAnswerService {
    /**
     * Marks the answer as correct
     *
     * @param answer The answer to mark as correct.
     * @throws DataIntegrityViolationException If an answer is already marked as
     *                                         correct.
     */
    void markCorrect(final UserAnswer answer);
}
