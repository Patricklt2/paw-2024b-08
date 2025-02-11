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
@Table(name = "thread_reports")
public class UserThreadReport extends Report {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "thread_reports_id_seq")
    @SequenceGenerator(sequenceName = "thread_reports_id_seq", name = "thread_reports_id_seq", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "thread_id")
    private UserThread reportedContent;

    /**
     * @param user           The user that created the report.
     * @param reportedThread The thread that was reported.
     * @param reportReason   The reason for the report.
     */
    public UserThreadReport(final User user, final UserThread reportedThread, final String reportReason) {
        super(user, reportReason);
        this.reportedContent = reportedThread;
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
    public UserThreadReport(final long id, final User user, final UserThread reportedContent, final String reportReason,
            final Date reportDate, final ReportStatus reportStatus) {
        super(user, reportReason, reportDate, reportStatus);
        this.id = id;
        this.reportedContent = reportedContent;
    }

    @Override
    public Long getId() {
        return id;
    }

    public UserThread getReportedThread() {
        return reportedContent;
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

        return Objects.equals(reportedContent, other.getReportedThread());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportedContent, id, getUser(), getReportDate(), getReportStatus(), getReportReason());
    }
}
