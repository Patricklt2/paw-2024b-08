package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.EmailValidation;

import java.util.Optional;

import ar.edu.itba.paw.models.UserWithoutRoles;

public interface EmailValidationService {
    /**
     * Add a new pending emailValidation in the Service.
     *
     * @param user The user to be validated.
     * @return The newly created EmailValidation.
     * @throws IllegalArgumentException If an email validation for that User already
     *                                  exists.
     */
    EmailValidation create(final UserWithoutRoles user);

    /**
     * Retrieve an Email Validation by its ID in the Service.
     *
     * @param id The ID of the user to be validated.
     * @return An emailValidation if found in the Service.
     */
    Optional<EmailValidation> findById(final long id);

    /**
     * Retrieve an Email Validation by its token in the Service.
     *
     * @param token The ID of the user to be validated.
     * @return An emailValidation if found in the Service.
     */
    Optional<EmailValidation> findByToken(final String token);

    /**
     * Retrieve an Email Validation Token by its ID in the Service.
     *
     * @param id The ID of the user to be validated.
     * @return A User's Validation token if found in the Service.
     */
    Optional<String> getToken(final long id);

    /**
     * Delete an Email Validation by its ID from the Service.
     *
     * @param id The ID of the user that has already been validated.
     */
    void deleteById(final long id);

    /**
     * Delete an Email Validation by its token from the Service.
     *
     * @param token The token of the user that has already been validated.
     */
    void deleteByToken(final String token);
}
