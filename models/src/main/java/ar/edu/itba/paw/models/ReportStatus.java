package ar.edu.itba.paw.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "report_status")
public class ReportStatus {
    @Id
    @Column
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(16)")
    private String status;

    @SuppressWarnings("unused")
    ReportStatus() {
        // Happy Hibernate noises
    }

    private ReportStatus(final long id, final String status) {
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

    public enum Type {
        OPEN(1, "OPEN"), APPROVED(2, "APPROVED"), REJECTED(3, "REJECTED");

        private final ReportStatus status;

        Type(final long id, final String status) {
            this.status = new ReportStatus(id, status);
        }

        public ReportStatus get() {
            return status;
        }

        @Override
        public String toString() {
            return status.toString();
        }
    }
}
