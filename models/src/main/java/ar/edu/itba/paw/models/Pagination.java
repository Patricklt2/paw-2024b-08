package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Objects;

public class Pagination<T> {
    private final List<T> content;
    private final int start;
    private final int limit;
    private final int total;

    public Pagination(List<T> content, int start, int limit, int total) {
        if (start < 0 || limit < 1)
            throw new IllegalArgumentException("Invalid Pagination parameters");

        this.content = content;
        this.start = start;
        this.limit = limit;
        this.total = total;
    }

    public List<T> getContent() {
        return content;
    }

    public int getStart() {
        return start;
    }

    public int getLimit() {
        return limit;
    }

    public int getTotal() {
        return total;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof Pagination<?> other))
            return false;

        return Objects.equals(content, other.getContent()) &&
                Objects.equals(start, other.getStart()) &&
                Objects.equals(limit, other.getLimit()) &&
                Objects.equals(total, other.getTotal());
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, start, limit, total);
    }

    @Override
    public String toString() {
        String contentClass = "Unknown";

        if (!content.isEmpty()) {
            contentClass = content.getFirst().getClass().getSimpleName();
        }

        return String.format("%s[Type T = %s, PageNumber = %d]",
                getClass().getSimpleName(), contentClass, getStart());
    }
}
