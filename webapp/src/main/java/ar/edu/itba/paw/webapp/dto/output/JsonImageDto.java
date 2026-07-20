package ar.edu.itba.paw.webapp.dto.output;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

public abstract class JsonImageDto {
    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("images");
    }

    static UriBuilder self(final Long id, final UriInfo uri) {
        return JsonImageDto.base(uri).path(id.toString());
    }

    static UriBuilder smol(final Long id, final UriInfo uri) {
        return JsonImageDto.self(id, uri).queryParam("s", "smol");
    }
}
