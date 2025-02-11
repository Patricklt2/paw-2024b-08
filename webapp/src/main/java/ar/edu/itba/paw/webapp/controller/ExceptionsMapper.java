package ar.edu.itba.paw.webapp.controller;

import javax.inject.Singleton;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.exceptions.*;

@Singleton
@Component
@Provider
public class ExceptionsMapper implements ExceptionMapper<Exception> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionsMapper.class);

    @Override
    public Response toResponse(Exception e) {
        // Force each exception to be handled by its own method
        return switch (e) {
            case ConstraintViolationException o -> toResponse(o);
            case IllegalArgumentException o -> toResponse(o);
            case InvalidAttachmentTypeException o -> toResponse(o);
            case NotFoundException o -> toResponse(o);
            case TagExistsException o -> toResponse(o);
            case UserAlreadyRepliedException o -> toResponse(o);
            case UserAlreadyVotedException o -> toResponse(o);
            case UserExistsException o -> toResponse(o);

            // Jersey exceptions
            case WebApplicationException o -> fail(o.getResponse().getStatusInfo().toEnum(), e);

            // Any unexpected exception goes here
            default -> fail(Status.INTERNAL_SERVER_ERROR, e);
        };
    }

    public Response toResponse(ConstraintViolationException e) {
        return fail(Status.BAD_REQUEST, e);
    }

    public Response toResponse(IllegalArgumentException e) {
        return fail(Status.BAD_REQUEST, e);
    }

    public Response toResponse(InvalidAttachmentTypeException e) {
        return fail(Status.BAD_REQUEST, e);
    }

    public Response toResponse(NotFoundException e) {
        return fail(Status.NOT_FOUND, e);
    }

    public Response toResponse(TagExistsException e) {
        return fail(Status.CONFLICT, e);
    }

    public Response toResponse(UserAlreadyRepliedException e) {
        return fail(Status.CONFLICT, e);
    }

    public Response toResponse(UserAlreadyVotedException e) {
        return fail(Status.CONFLICT, e);
    }

    public Response toResponse(UserExistsException e) {
        return fail(Status.CONFLICT, e);
    }

    private Response fail(Status status, Exception e) {
        LOGGER.error("API error", e);
        return Response.status(status).build();
    }
}
