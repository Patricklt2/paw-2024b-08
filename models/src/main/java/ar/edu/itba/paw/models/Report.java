package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public abstract class Report implements Identified<Long> {
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "report_reason", nullable = false)
    private String reportReason;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Date reportDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "report_status")
    @SuppressWarnings("FieldMayBeFinal")
    private ReportStatus reportStatus = ReportStatus.Type.OPEN.get();

    /**
     * @param user         The user that created the report.
     * @param reportReason The reason for the report.
     */
    public Report(final User user, final String reportReason) {
        this.user = user;
        this.reportReason = reportReason;
    }

    /**
     * Constructor for testing purposes
     *
     * @param user         Test user
     * @param reportReason Test reason
     * @param reportDate   Test date
     * @param reportStatus Test status
     */
    public Report(final User user, final String reportReason, final Date reportDate, final ReportStatus reportStatus) {
        this.user = user;
        this.reportReason = reportReason;
        this.reportDate = reportDate;
        this.reportStatus = reportStatus;
    }

    public User getUser() {
        return user;
    }

    public String getReportReason() {
        return reportReason;
    }

    public Date getReportDate() {
        return reportDate;
    }

    public ReportStatus getReportStatus() {
        return reportStatus;
    }

    /**
     * Sets the reported status.
     *
     * @param status The status to set.
     * @return {@code this} for method chaining.
     */
    public Report setReportStatus(final ReportStatus status) {
        this.reportStatus = status;
        return this;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s]",
                getClass().getSimpleName(),
                getId(),
                getUser());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(o instanceof Report other))
            return false;

        return Objects.equals(this.getId(), other.getId())
                && Objects.equals(user, other.getUser())
                && Objects.equals(reportReason, other.getReportReason())
                && Objects.equals(reportDate, other.getReportDate())
                && Objects.equals(reportStatus, other.getReportStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, reportDate, reportStatus, reportReason, getId());
    }
}
