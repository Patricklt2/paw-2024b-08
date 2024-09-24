package ar.edu.itba.paw.models;

public enum ReportStatus {
    OPEN(1, "OPEN"), APPROVED(2, "APPROVED"), REJECTED(3, "REJECTED");

    private final long id;
    private final String status;

    ReportStatus(final long id, final String status) {
        this.id = id;
        this.status = status;
    }

    @Override
    public String toString() {
        return status;
    }

    public long getId() {
        return id;
    }
}
