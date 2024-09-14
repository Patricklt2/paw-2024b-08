package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Objects;

public class Pagination<T> {
    private final List<T> content;
    private final long pageNumber;
    private final long pageSize;
    private final long total;

    public Pagination(List<T> content, long pageNumber, long pageSize, long total) {
        if (pageNumber < 1 || pageSize < 1)
            throw new IllegalArgumentException("Invalid Pagination parameters");

        this.content = content;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.total = total;
    }

    public List<T> getContent() {
        return content;
    }

    public long getPageNumber() {
        return pageNumber;
    }

    public long getPageSize() {
        return pageSize;
    }

    public long getTotal() {
        return total;
    }

    public long getTotalPages() {
        return (long) Math.ceil(total / (float) pageSize);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof Pagination<?> other))
            return false;

        return Objects.equals(content, other.getContent()) &&
                Objects.equals(pageNumber, other.getPageNumber()) &&
                Objects.equals(pageSize, other.getPageSize()) &&
                Objects.equals(total, other.getTotal());
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, pageNumber, pageSize, total);
    }

    @Override
    public String toString() {
        String contentClass = "Unknown";

        if (!content.isEmpty()) {
            contentClass = content.getFirst().getClass().getSimpleName();
        }

        return String.format("%s[Type T = %s, PageNumber = %d, TotalPages = %d]",
                getClass().getSimpleName(), contentClass, getPageNumber(), getTotalPages());
    }
}
