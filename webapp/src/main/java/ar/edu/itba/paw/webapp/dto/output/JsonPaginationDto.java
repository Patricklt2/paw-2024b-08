package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import ar.edu.itba.paw.models.Pagination;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonPaginationDto<T> {
    private int start;
    private int limit;
    private long size;
    private List<URI> results;

    @FunctionalInterface
    public interface URIGenerator<T> {
        public URI identify(T o);
    }

    public JsonPaginationDto(final Pagination<T> pagination, final URIGenerator<T> generator) {
        this.start = pagination.getStart();
        this.limit = pagination.getLimit();
        this.size = pagination.getContent().size();
        this.results = pagination.getContent().stream().map(generator::identify).toList();
    }
}
