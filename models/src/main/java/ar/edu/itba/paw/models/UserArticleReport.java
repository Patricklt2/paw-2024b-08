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
@Table(name = "article_reports")
public class UserArticleReport extends Report {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "article_reports_id_seq")
    @SequenceGenerator(sequenceName = "article_reports_id_seq", name = "article_reports_id_seq", allocationSize = 1)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "article_id")
    private UserArticle reportedContent;

    /**
     * @param user            The user that created the report.
     * @param reportedArticle The article that was reported.
     * @param reportReason    The reason for the report.
     */
    public UserArticleReport(final User user, final UserArticle reportedArticle, final String reportReason) {
        super(user, reportReason);
        this.reportedContent = reportedArticle;
    }

    /**
     * For testing Purposes
     *
     * @param id              Test Id
     * @param user            Test user
     * @param reportReason    Test reason
     * @param reportDate      Test date
     * @param reportStatus    Test status
     * @param reportedContent Test content
     */
    public UserArticleReport(final long id, final User user, final String reportReason, final Date reportDate,
            final ReportStatus reportStatus, final UserArticle reportedContent) {
        super(user, reportReason, reportDate, reportStatus);
        this.id = id;
        this.reportedContent = reportedContent;
    }

    @Override
    public Long getId() {
        return id;
    }

    public UserArticle getReportedArticle() {
        return reportedContent;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%d, user=%s, reportedAnswer=%s, reportReason=%s, reportStatus=%s]",
                getClass().getSimpleName(), getId(), getUser(), getReportedArticle(), getReportReason(),
                getReportStatus());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;

        if (!(super.equals(o) && o instanceof UserArticleReport other))
            return false;

        return Objects.equals(reportedContent, other.getReportedArticle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(reportedContent, id, getUser(), getReportDate(), getReportStatus(), getReportReason());
    }
}
