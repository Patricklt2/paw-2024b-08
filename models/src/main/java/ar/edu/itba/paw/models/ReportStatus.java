package ar.edu.itba.paw.models;

import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "report_status")
public class ReportStatus implements Identified<Long> {
    @Id
    @Column
    private long id;

    @Column(unique = true, columnDefinition = "VARCHAR(16)")
    private String status;

    private ReportStatus(final long id, final String status) {
        this.id = id;
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return status;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, status);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof ReportStatus other))
            return false;

        return Objects.equals(id, other.getId()) &&
                Objects.equals(status, other.status);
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
