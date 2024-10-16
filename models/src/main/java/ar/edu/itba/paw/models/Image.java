package ar.edu.itba.paw.models;

import java.util.Arrays;
import java.util.Objects;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

/**
 * Represents an image.
 */
@Entity
@Table(name = "images")
public class Image implements Identified<Long> {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "images_id_seq")
    @SequenceGenerator(sequenceName = "images_id_seq", name = "images_id_seq", allocationSize = 1)
    private long id;

    @Column
    @Basic(fetch = FetchType.LAZY)
    private byte[] content;

    @SuppressWarnings("unused")
    Image() {
        // Happy Hibernate noises
    }

    /**
     * @param content The image content.
     */
    public Image(final byte[] content) {
        this.content = content;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The image content.
     */
    public byte[] getContent() {
        return content;
    }

    /**
     * @implNote Super slow equals method, checks both image contents are equal.
     *           DON'T USE THIS IN PRODUCTION.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Image other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Arrays.equals(content, other.getContent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d]", getClass().getSimpleName(), getId());
    }
}
