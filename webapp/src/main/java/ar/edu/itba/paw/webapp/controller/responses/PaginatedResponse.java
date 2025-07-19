package ar.edu.itba.paw.webapp.controller.responses;

import java.net.URI;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto.URIGenerator;

/**
 * This saves at least 5 hours of our lives.
 * Simple and straightforward replacement for {@link Response#ok(Object)} that
 * automatically generates pagination links for the given {@link Pagination}.
 */
public abstract class PaginatedResponse {
    /**
     * Create a new ResponseBuilder that contains a paginated representation.
     * It is the callers responsibility to wrap the actual entity with
     * {@link GenericEntity} if preservation of its generic type is required.
     *
     * @param page      the paginated representation entity data.
     * @param generator a function that generates URIs for each entity in the page.
     * @param uri       the UriInfo to build rels.
     * @return a new response builder.
     */
    public static <T> ResponseBuilder ok(final Pagination<T> page, final URIGenerator<T> generator, final UriInfo uri) {
        return paginate(Response.ok(new JsonPaginationDto<>(page, generator)), page, uri);
    }

    private static ResponseBuilder paginate(final ResponseBuilder response, final Pagination<?> page,
            final UriInfo uri) {
        final URI prev = uri.getRequestUriBuilder()
                .replaceQueryParam("start", Math.max(0, page.getStart() - page.getLimit()))
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final URI next = uri.getRequestUriBuilder()
                .replaceQueryParam("start", Math.min(page.getStart() + page.getLimit(), page.getTotal()))
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final boolean has_prev = page.getStart() > 0; // page.getStart() != 0
        final boolean has_next = page.getStart() + page.getLimit() < page.getTotal();

        if (has_prev) {
            response.link(prev, "prev");
        }

        if (has_next) {
            response.link(next, "next");
        }

        return response;
    }
}
