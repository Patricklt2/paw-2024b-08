package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

public class Report extends Identified<Long> {
    final UserWithoutRoles user;
    final String reportReason;
    final Timestamp reportDate;
    final ReportStatus reportStatus;

    public Report(final long reportId, final UserWithoutRoles user, final String reportReason, final Timestamp reportDate, final ReportStatus reportStatus) {
        super(reportId);
        this.user = user;
        this.reportReason = reportReason;
        this.reportDate = reportDate;
        this.reportStatus = reportStatus;
    }

    public UserWithoutRoles getUser() {
        return user;
    }

    public String getReportReason() {
        return reportReason;
    }

    public Timestamp getReportDate() {
        return reportDate;
    }

    public ReportStatus getReportStatus() {
        return reportStatus;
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

        if (!(super.equals(o) && o instanceof Report other))
            return false;

        return Objects.equals(user, other.getUser())
                && Objects.equals(reportReason, other.getReportReason())
                && Objects.equals(reportDate, other.getReportDate())
                && Objects.equals(reportStatus, other.getReportStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, reportDate, reportStatus, reportReason ,getId());
    }
}
