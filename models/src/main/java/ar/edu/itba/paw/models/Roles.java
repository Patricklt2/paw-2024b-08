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
public class Roles {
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

    private Roles(String role) {
        this.role = role;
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

    public enum Type {
        USER("USER"), ADMIN("ADMIN"), BLOCKED("BLOCKED"), ROOT_ADMIN("ROOT_ADMIN");

        private final Roles rol;

        Type(String role) {
            this.rol = new Roles(role);
        }

        public Roles get() {
            return rol;
        }
    }
}
