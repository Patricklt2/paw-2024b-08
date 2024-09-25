package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

public class UserThreadReport extends Report {

    final UserThread reportedThread;

    public UserThreadReport(final long reportId,
                            final UserWithoutRoles user,
                            final UserThread reportedThread,
                            final String reportReason,
                            final Timestamp reportDate, final ReportStatus reportStatus) {
        super(reportId, user, reportReason, reportDate, reportStatus);
        this.reportedThread = reportedThread;
    }

    public UserThread getReportedThread() {
        return reportedThread;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, reportedThread=%s, reportReason=%s, reportStatus=%s]",
                getClass().getSimpleName(),
                getId(),
                getUser(),
                getReportedThread(),
                getReportReason(),
                getReportStatus());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof UserThreadReport other))
            return false;

        return Objects.equals(reportedThread, other.getReportedThread());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportedThread, getId(), getUser(), getReportDate(), getReportStatus(), getReportReason());
    }
}
