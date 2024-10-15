package ar.edu.itba.paw.models;

import java.util.List;

/**
 * Represents something with attachments (a list of the
 * attachments' ids).
 */
public interface WithAttachments {
    /**
     * @return The attachment ids' list.
     */
    List<Long> getAttachments();
}
