package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

public class Report extends Identified<Long> {
    final long userId;
    final long reportedItemId;
    final long reportedUserId;
    final String reportType;
    final String reportReason;
    final Timestamp reportDate;
    final String reportStatus;

    public Report(final long reportId, final long userId, final long reportedItemId, final long reportedUserId, final String reportType, final String reportReason, final Timestamp reportDate, final String reportStatus) {
        super(reportId);
        this.userId = userId;
        this.reportedItemId = reportedItemId;
        this.reportedUserId = reportedUserId;
        this.reportType = reportType;
        this.reportReason = reportReason;
        this.reportDate = reportDate;
        this.reportStatus = reportStatus;
    }

    public long getUserId() {
        return userId;
    }

    public long getReportedItemId() {
        return reportedItemId;
    }

    public long getReportedUserId() {
        return reportedUserId;
    }

    public String getReportType() {
        return reportType;
    }

    public String getReportReason() {
        return reportReason;
    }

    public Timestamp getReportDate() {
        return reportDate;
    }

    public String getReportStatus() {
        return reportStatus;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, userId=%d, reportedItemId=%d, reportedUserId=%d, reportType=%s]",
                getClass().getSimpleName(),
                getId(),
                getUserId(),
                getReportedItemId(),
                getReportedUserId(),
                getReportType());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof Report other))
            return false;

        return Objects.equals(reportType, other.getReportType())
                && Objects.equals(userId, other.getUserId())
                && Objects.equals(reportedItemId, other.getReportedItemId())
                && Objects.equals(reportedUserId, other.getReportedUserId())
                && Objects.equals(reportReason, other.getReportReason())
                && Objects.equals(reportDate, other.getReportDate())
                && Objects.equals(reportStatus, other.getReportStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, reportedItemId, reportedUserId, reportType, reportDate, reportStatus);
    }
}
