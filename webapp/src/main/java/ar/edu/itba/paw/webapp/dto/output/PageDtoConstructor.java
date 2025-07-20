package ar.edu.itba.paw.webapp.dto.output;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

@FunctionalInterface
public interface PageDtoConstructor<T> {
    public Object construct(Pagination<T> o, UriInfo uri);
}
