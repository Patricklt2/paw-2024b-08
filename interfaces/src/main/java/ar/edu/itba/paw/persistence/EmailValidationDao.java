package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import java.util.Optional;

public interface EmailValidationDao {
    /**
     * Add a new pending emailValidation in the DB.
     *
     * @param id The ID of the user to be validated.
     * @param token The security token used to validate the User.
     * @return The newly created EmailValidation.
     * @throws InvalidEntryException If an email validation for that User already exists.
     */
    EmailValidation create(final long id, final String token);

    /**
     * Retrieve an Email Validation by its ID in the DB.
     *
     * @param id The ID of the user to be validated.
     * @return An emailValidation if found in the DB.
     */
    Optional<EmailValidation> findById(final long id);

    /**
     * Retrieve an Email Validation by its token in the DB.
     *
     * @param token The token of the user to be validated.
     * @return An emailValidation if found in the DB.
     */
    Optional<EmailValidation> findByToken(final String token);

    /**
     * Retrieve an Email Validation Token by its ID in the DB.
     *
     * @param id The ID of the user to be validated.
     * @return A User's Validation token if found in the DB.
     */
    Optional<String> getToken(final long id);

    /**
     * Delete an Email Validation by its ID from the DB.
     *
     * @param id The ID of the user that has already been validated.
     */
    void deleteById(final long id);

    /**
     * Delete an Email Validation by its token from the DB.
     *
     * @param token The token of the user that has already been validated.
     */
    void deleteByToken(final String token);
}
