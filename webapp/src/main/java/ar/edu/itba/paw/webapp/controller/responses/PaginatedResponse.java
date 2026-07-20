package ar.edu.itba.paw.webapp.controller.responses;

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

        final var first = uri.getRequestUriBuilder()
                .replaceQueryParam("start", 0)
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final var lastStart = page.getTotal() == 0
                ? 0
                : ((page.getTotal() - 1) / page.getLimit()) * page.getLimit();

        final var last = uri.getRequestUriBuilder()
                .replaceQueryParam("start", lastStart)
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final var prev = uri.getRequestUriBuilder()
                .replaceQueryParam("start", Math.max(0, page.getStart() - page.getLimit()))
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final var next = uri.getRequestUriBuilder()
                .replaceQueryParam("start", Math.min(page.getStart() + page.getLimit(), page.getTotal()))
                .replaceQueryParam("limit", page.getLimit())
                .build();

        final var has_prev = page.getStart() > 0; // page.getStart() != 0
        final var has_next = page.getStart() + page.getLimit() < page.getTotal();

        response.link(first, "first");
        response.link(last, "last");

        if (has_prev)
            response.link(prev, "prev");
        if (has_next)
            response.link(next, "next");

        return response;
    }
}
