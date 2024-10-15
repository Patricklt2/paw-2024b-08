package ar.edu.itba.paw.models;

/**
 * Represents an entity that has an identifier {@code id}.
 * 
 * <pre>
 * {@literal @}Id
 * {@literal @}GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq")
 * private final ID id;
 * </pre>
 * 
 * @param <ID> The type of the identifier.
 */
public interface Identified<ID> {
    /**
     * @return The identifier of the entity.
     */
    ID getId();
}
