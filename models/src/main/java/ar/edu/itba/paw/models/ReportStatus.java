package ar.edu.itba.paw.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "report_status")
public enum ReportStatus {
    OPEN(1, "OPEN"), APPROVED(2, "APPROVED"), REJECTED(3, "REJECTED");

    @Id
    @Column
    private final long id;

    @Column(unique = true, columnDefinition = "VARCHAR(16)")
    private final String status;

    ReportStatus(final long id, final String status) {
        this.id = id;
        this.status = status;
    }

    @Override
    public String toString() {
        return status;
    }

    public long getId() {
        return id;
    }
}
