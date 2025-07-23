package ar.edu.itba.paw.webapp.dto.output;

import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;

@FunctionalInterface
public interface PageDtoConstructor<T> {
    public List<?> construct(Pagination<T> o, UriInfo uri);
}
