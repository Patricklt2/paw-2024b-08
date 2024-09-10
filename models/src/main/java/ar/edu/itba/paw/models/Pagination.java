package ar.edu.itba.paw.models;

import java.util.List;
import java.util.Objects;

public class Pagination<T> {
    private final List<T> content;
    private final long pageNumber;
    private final long pageSize;
    private final long total;

    /**
     * Exampel usage:
     * {@snippet :
     * private final Pagination<Thread> getUserThreads(long userId, long pageNumber, long pageSize) {
     *     List<Thread> users = jdbcTemplate.query("SELECT * FROM threads WHERE user_id = ? LIMIT ? OFFSET ?",
     *             ROW_MAPPER,
     *             userId,
     *             pageSize,
     *             (pageNumber - 1) * pageSize);
     * 
     *     long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM threads WHERE user_id = ?", Long.class, 1);
     * 
     *     return new Pagination<>(users, pageNumber, pageSize, total);
     * }
     * }
     * 
     * @param content    The content of the page
     * @param pageNumber The number of the page
     * @param pageSize   The number of elements per page (NOT content.size())
     * @param total      The total number of elements across all pages
     * @throws IllegalArgumentException If pageNumber or pageSize are less than 1
     */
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
}
