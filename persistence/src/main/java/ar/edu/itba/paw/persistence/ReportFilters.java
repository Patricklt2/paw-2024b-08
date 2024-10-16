package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.ReportStatus;

public enum ReportFilters {
    All(),
    Open(ReportStatus.OPEN, false),
    Approved(ReportStatus.APPROVED),
    Rejected(ReportStatus.REJECTED);

    final String query;
    final boolean includeHidden;

    ReportFilters(final ReportStatus status, final boolean includeHidden) {
        this.query = query(status.toString());
        this.includeHidden = includeHidden;
    }

    ReportFilters(final ReportStatus status) {
        this(status, true);
    }

    ReportFilters() {
        this.query = "";
        this.includeHidden = true;
    }

    private static String query(final String status) {
        return String.format("WHERE statuses.status = '%s'", status);
    }

    public String getQuery() {
        return includeHidden ? query : String.format("%s AND NOT content.isHidden", query);
    }

    @Override
    public String toString() {
        return query;
    }
}
