package ar.edu.itba.paw.models;

import java.util.List;
import java.util.UUID;

/**
 * Represents a user created content with attachments (a list of the
 * attachments' ids).
 */
public abstract class UserContentWithAttachments extends UserContent {
    private final List<String> attachments;

    /**
     * @param id          The identifier of the user created content.
     * @param userID      The identifier of the user that created the content.
     * @param body        The body of the content.
     * @param createdAt   The creation date of the content.
     * @param attachments The attachments of the content.
     */
    public UserContentWithAttachments(final UUID id, final String userID, final String body, final String createdAt,
            final List<String> attachments) {
        super(id, userID, body, createdAt);

        this.attachments = attachments;
    }

    /**
     * @return The attachment ids' list.
     */
    public List<String> getAttachments() {
        return attachments;
    }
}
