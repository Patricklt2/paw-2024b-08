package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Objects;

public class UserAnswerReport extends Report {
    final UserAnswer reportedAnswer;

    public UserAnswerReport(final long reportId,
                            final UserWithoutRoles user,
                            final UserAnswer reportedAnswer,
                            final String reportReason,
                            final Timestamp reportDate, final ReportStatus reportStatus) {
        super(reportId, user, reportReason, reportDate, reportStatus);
        this.reportedAnswer = reportedAnswer;
    }

    public UserAnswer getReportedAnswer() {
        return reportedAnswer;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, reportedAnswer=%s, reportReason=%s, reportStatus=%s]",
                getClass().getSimpleName(),
                getId(),
                getUser(),
                getReportedAnswer(),
                getReportReason(),
                getReportStatus());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof UserAnswerReport other))
            return false;

        return Objects.equals(reportedAnswer, other.getReportedAnswer());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportedAnswer, getId(), getUser(), getReportDate(), getReportStatus(), getReportReason());
    }
}
