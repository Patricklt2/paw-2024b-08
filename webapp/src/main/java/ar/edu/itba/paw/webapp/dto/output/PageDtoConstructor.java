package ar.edu.itba.paw.webapp.dto.output;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

@FunctionalInterface
public interface PageDtoConstructor<I, O> {
    public O[] construct(Pagination<I> page, UriInfo uri);
}
