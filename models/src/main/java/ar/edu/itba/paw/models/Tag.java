package ar.edu.itba.paw.models;

import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents a tag.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "tags")
public class Tag implements Identified<Long>, Comparable<Tag> {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tags_id_seq")
    @SequenceGenerator(sequenceName = "tags_id_seq", name = "tags_id_seq", allocationSize = 1)
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(255)")
    private String tag;

    /**
     * @param tag The tag name.
     */
    public Tag(final String tag) {
        this.tag = tag;
    }

    /**
     * For testing purposes
     *
     * @param id  Test id
     * @param tag Test tag
     */
    public Tag(final long id, final String tag) {
        this.id = id;
        this.tag = tag;
    }

    @Override
    public Long getId() {
        return id;
    }

    /**
     * @return The tag name.
     */
    public String getTag() {
        return tag;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Tag other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(tag, other.getTag());
    }

    @Override
    public int compareTo(final Tag o) {
        return Long.compare(id, o.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tag);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, tag=%s]", getClass().getSimpleName(), getId(), getTag());
    }
}
