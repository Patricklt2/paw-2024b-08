package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonPaginationDto<T> {
    private Links _links;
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
        this.size = pagination.getContent().size();
        this.results = pagination.getContent().stream().map(generator::identify).toList();

        final Links links;

        final URI prev = uri.getAbsolutePathBuilder()
                .queryParam("start", Math.max(0, this.start - this.limit))
                .queryParam("limit", this.limit)
                .build();

        final URI next = uri.getAbsolutePathBuilder()
                .queryParam("start", Math.min(this.start + this.limit, pagination.getTotal()))
                .queryParam("limit", this.limit)
                .build();

        final boolean has_prev = this.start > 0; // this.start != 0
        final boolean has_next = this.start + this.limit < pagination.getTotal();

        if (has_prev && has_next) {
            links = new PrevNext(prev, next);
        } else if (has_prev) {
            links = new Prev(prev);
        } else if (has_next) {
            links = new Next(next);
        } else {
            links = new Links();
        }

        this._links = links;
    }

    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    private static class Links {
    };

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    private static class Prev extends Links {
        private URI prev;
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    private static class Next extends Links {
        private URI next;
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    private static class PrevNext extends Links {
        private URI prev;
        private URI next;
    }
}
