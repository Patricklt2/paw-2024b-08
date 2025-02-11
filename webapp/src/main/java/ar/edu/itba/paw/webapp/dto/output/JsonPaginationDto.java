package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonPaginationDto<T> {
    private Map<String, URI> _links;
    private int start;
    private int limit;
    private long size;
    private List<URI> results;

    @FunctionalInterface
    public interface URIGenerator<T> {
        public URI identify(T o);
    }

    public JsonPaginationDto(final Pagination<T> pagination, final URIGenerator<T> generator, final UriInfo uri) {
        this.start = pagination.getStart();
        this.limit = pagination.getLimit();
        this.size = pagination.getTotal();
        this.results = pagination.getContent().stream().map(generator::identify).toList();

        final Map<String, URI> links = new HashMap<>();

        if (this.start > this.limit) {
            links.put("prev", uri.getAbsolutePathBuilder()
                    .queryParam("start", this.start - this.limit)
                    .queryParam("limit", this.limit)
                    .build());
        }

        if (this.start + this.limit < this.size) {
            links.put("next", uri.getAbsolutePathBuilder()
                    .queryParam("start", this.start + this.limit)
                    .queryParam("limit", this.limit)
                    .build());
        }

        this._links = links;
    }
}
