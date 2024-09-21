package ar.edu.itba.paw.models;

import java.util.Objects;

/**
 * Represents an entity that has an identifier {@code id}.
 * 
 * @param <ID> The type of the identifier.
 */
public abstract class Identified<ID> {
    private final ID id;

    /**
     * @param id The identifier of the entity.
     */
    public Identified(final ID id) {
        this.id = id;
    }

    /**
     * @return The identifier of the entity.
     */
    public ID getId() {
        return id;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Identified<?> other))
            return false;

        return Objects.equals(id, other.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s]", getClass().getSimpleName(), getId().toString());
    }
}
