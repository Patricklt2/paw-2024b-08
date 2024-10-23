package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.ReportStatus;

public enum ReportFilters {
    All(),
    Open(ReportStatus.Type.OPEN.get(), false),
    Approved(ReportStatus.Type.APPROVED.get()),
    Rejected(ReportStatus.Type.REJECTED.get());

    final String query;
    final boolean includeHidden;

    ReportFilters(final ReportStatus status, final boolean includeHidden) {
        this.query = query(status.getId());
        this.includeHidden = includeHidden;
    }

    ReportFilters(final ReportStatus status) {
        this(status, true);
    }

    ReportFilters() {
        this.query = "";
        this.includeHidden = true;
    }

    private static String query(final long status) {
        return String.format("WHERE r.report_status = %d", status);
    }

    public String getQuery() {
        return includeHidden ? query : String.format("%s AND NOT is_hidden", query);
    }

    @Override
    public String toString() {
        return query;
    }
}
