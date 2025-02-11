package ar.edu.itba.paw.models;

import java.util.Date;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "answer_reports")
public class UserAnswerReport extends Report {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answer_reports_id_seq")
    @SequenceGenerator(sequenceName = "answer_reports_id_seq", name = "answer_reports_id_seq", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "answer_id")
    private UserAnswer reportedContent;

    /**
     * @param user           The user that created the report.
     * @param reportedAnswer The answer that was reported.
     * @param reportReason   The reason for the report.
     */
    public UserAnswerReport(final User user, final UserAnswer reportedAnswer, final String reportReason) {
        super(user, reportReason);
        this.reportedContent = reportedAnswer;
    }

    /**
     * For testing Purposes
     *
     * @param id              Test Id
     * @param user            Test user
     * @param reportedContent Test content
     * @param reportReason    Test reason
     * @param reportDate      Test date
     * @param reportStatus    Test status
     */
    public UserAnswerReport(final long id, final User user, final UserAnswer reportedContent, final String reportReason,
            final Date reportDate, final ReportStatus reportStatus) {
        super(user, reportReason, reportDate, reportStatus);
        this.id = id;
        this.reportedContent = reportedContent;
    }

    @Override
    public Long getId() {
        return id;
    }

    public UserAnswer getReportedAnswer() {
        return reportedContent;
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

        return Objects.equals(reportedContent, other.getReportedAnswer());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportedContent, id, getUser(), getReportDate(), getReportStatus(), getReportReason());
    }
}
