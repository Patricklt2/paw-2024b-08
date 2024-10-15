package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import ar.edu.itba.paw.models.User;

public interface EmailValidationDao {
    /**
     * Add a new pending emailValidation in the DB.
     *
     * @param user  The user to be validated.
     * @param token The security token used to validate the User.
     * @return The newly created EmailValidation.
     * @throws InvalidEntryException If an email validation for that User already
     *                               exists.
     */
    EmailValidation create(final User user, final String token);

    /**
     * Retrieve an Email Validation by its ID in the DB.
     *
     * @param id The ID of the user to be validated.
     * @return An emailValidation if found in the DB.
     */
    EmailValidation find(final long id);

    /**
     * Retrieve an Email Validation by its token in the DB.
     *
     * @param token The token of the user to be validated.
     * @return An EmailValidation if found in the DB.
     */
    EmailValidation findByToken(final String token);

    /**
     * Delete an Email Validation from the DB.
     *
     * @param validation The EmailValidation to be deleted.
     */
    void delete(final EmailValidation validation);
}
