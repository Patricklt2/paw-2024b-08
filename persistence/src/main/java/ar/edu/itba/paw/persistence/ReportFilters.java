package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.ReportStatus;

public enum ReportFilters {
    All(),
    Open(ReportStatus.Type.OPEN.get(), false),
    Approved(ReportStatus.Type.APPROVED.get(), false),
    Rejected(ReportStatus.Type.REJECTED.get(), false);

    final String query;
    final String sqlQuery;
    final boolean includeHidden;

    ReportFilters(final ReportStatus status, final boolean includeHidden) {
        this.query = query(status.getId());
        this.sqlQuery = sqlQuery(status.getId());
        this.includeHidden = includeHidden;
    }

    ReportFilters(final ReportStatus status) {
        this(status, false);
    }

    ReportFilters() {
        this.query = "WHERE 1=1";
        this.sqlQuery = "WHERE 1=1";
        this.includeHidden = false;
    }

    private static String query(final long status) {
        return String.format("WHERE reportStatus.id = %d", status);
    }

    private static String sqlQuery(final long status) {
        return String.format("WHERE report_status = %d", status);
    }

    public String getQuery() {
        return includeHidden ? query : String.format("%s AND reportedContent.isHidden = false", query);
    }

    public String getSqlQuery() {
        return includeHidden ? sqlQuery : String.format("%s AND NOT is_hidden", sqlQuery);
    }

    @Override
    public String toString() {
        return query;
    }
}
