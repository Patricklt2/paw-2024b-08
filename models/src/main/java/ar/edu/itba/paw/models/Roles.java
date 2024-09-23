package ar.edu.itba.paw.models;

public enum Roles {
    USER("USER"), ADMIN("ADMIN"), BLOCKED("BLOCKED");

    private final String role;

    Roles(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return role;
    }
}
