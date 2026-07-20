package ar.edu.itba.paw.webapp.controller.responses;

import java.net.URI;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

public abstract class PaginatedResponse {
    /**
     * Creates a ResponseBuilder that contains a paginated representation.
     *
     * @param <T>  the type of the data.
     * @param data the data array.
     * @param page the paginated data.
     * @param uri  the UriInfo to build rels.
     * @return a new response builder.
     */
    public static <T> ResponseBuilder ok(final T[] data, final Pagination<?> page, final UriInfo uri) {
        final var response = Response.ok(data);

        final URI first = uri.getRequestUriBuilder()
                .replaceQueryParam("start", 0)
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final long lastStart = page.getTotal() == 0
                ? 0
                : (long) ((page.getTotal() - 1) / page.getLimit()) * page.getLimit();

        final URI last = uri.getRequestUriBuilder()
                .replaceQueryParam("start", lastStart)
                .replaceQueryParam("limit", page.getLimit())
                .build();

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

        response.link(first, "first");
        response.link(last, "last");

        if (has_prev)
            response.link(prev, "prev");
        if (has_next)
            response.link(next, "next");

        return response;
    }
}
