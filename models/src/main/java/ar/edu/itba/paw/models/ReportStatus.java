package ar.edu.itba.paw.models;

public enum ReportStatus {
    OPEN("OPEN"), APPROVED("APPROVED"), REJECTED("REJECTED");

    private final String status;

    ReportStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return status;
    }
}
