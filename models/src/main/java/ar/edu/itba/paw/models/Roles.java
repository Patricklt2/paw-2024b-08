package ar.edu.itba.paw.models;

import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "roles")
public class Roles implements Identified<Long>, Comparable<Roles> {
    @Id
    @Column(insertable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "roles_id_seq")
    @SequenceGenerator(sequenceName = "roles_id_seq", name = "roles_id_seq", allocationSize = 1)
    @SuppressWarnings("unused")
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(16)")
    private String role;

    @SuppressWarnings("unused")
    Roles() {
        // Happy Hibernate noises
    }

    private Roles(final long id, final String role) {
        this.role = role;
        this.id = id;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String toString() {
        return role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(role);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Roles other))
            return false;

        return Objects.equals(role, other.role);
    }

    @Override
    public int compareTo(Roles o) {
        return Long.compare(id, o.getId());
    }

    public enum Type {
        USER(1, "USER"),
        ADMIN(2, "ADMIN"),
        BLOCKED(3, "BLOCKED"),
        ROOT_ADMIN(4, "ROOT_ADMIN");

        private final Roles rol;

        Type(final long id, final String role) {
            this.rol = new Roles(id, role);
        }

        public Roles get() {
            return rol;
        }
    }
}
