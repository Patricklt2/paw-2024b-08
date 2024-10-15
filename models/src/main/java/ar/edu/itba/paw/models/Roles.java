package ar.edu.itba.paw.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

@Entity
@Table(name = "report_status")
public enum Roles {
    USER("USER"), ADMIN("ADMIN"), BLOCKED("BLOCKED"), ROOT_ADMIN("ROOT_ADMIN");

    @Id
    @Column(insertable = false, updatable = false)
    @ManyToMany(mappedBy = "roles")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "report_status_id_seq")
    @SuppressWarnings("unused")
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(16)")
    private final String role;

    Roles(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return role;
    }
}
