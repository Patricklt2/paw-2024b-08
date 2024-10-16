package ar.edu.itba.paw.models;

import java.util.Set;

/**
 * Represents something with attachments (a set of the
 * attachments' ids).
 */
public interface WithAttachments {
    /**
     * @return The attachment ids' set.
     */
    Set<Long> getAttachments();
}
