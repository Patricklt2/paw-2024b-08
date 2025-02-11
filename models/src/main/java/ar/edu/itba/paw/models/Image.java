package ar.edu.itba.paw.models;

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

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents an image.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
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

    /**
     * @param content The image content.
     */
    public Image(final byte[] content) {
        this.content = content;
    }

    /**
     * For testing purposes
     *
     * @param id      Test id
     * @param content Test content
     */
    public Image(final long id, final byte[] content) {
        this.id = id;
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
     * @implNote For performance reasons, this method only compares the IDs.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Image other))
            return false;

        return Objects.equals(id, other.getId());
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
