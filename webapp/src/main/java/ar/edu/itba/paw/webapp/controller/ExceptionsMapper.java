package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import ar.edu.itba.paw.models.exceptions.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Provider
public class ExceptionsMapper implements ExceptionMapper<Exception> {
    @Override
    public Response toResponse(Exception e) {
        // Force each exception to be handled by its own method
        return switch (e) {
            case IllegalArgumentException o -> toResponse(o);
            case InvalidAttachmentTypeException o -> toResponse(o);
            case NotFoundException o -> toResponse(o);
            case TagExistsException o -> toResponse(o);
            case UserAlreadyRepliedException o -> toResponse(o);
            case UserAlreadyVotedException o -> toResponse(o);
            case UserExistsException o -> toResponse(o);
            case CommunityExistsException o -> toResponse(o);

            // Jersey exceptions
            case WebApplicationException o -> fail(o.getResponse().getStatusInfo().toEnum(), e);

            // Spring Security exceptions
            case AccessDeniedException o -> toResponse(o);
            case AuthenticationException o -> toResponse(o);

            // Any unexpected exception goes here
            default -> fail(Status.INTERNAL_SERVER_ERROR, e);
        };
    }

    public Response toResponse(IllegalArgumentException e) {
        return fail(Status.BAD_REQUEST, e);
    }

    public Response toResponse(InvalidAttachmentTypeException e) {
        return fail(Status.BAD_REQUEST, e);
    }

    public Response toResponse(AuthenticationException e) {
        return fail(Status.UNAUTHORIZED, e);
    }

    public Response toResponse(AccessDeniedException e) {
        return fail(Status.FORBIDDEN, e);
    }

    public Response toResponse(NotFoundException e) {
        return fail(Status.NOT_FOUND, e);
    }

    public Response toResponse(TagExistsException e) {
        return fail(Status.CONFLICT, e);
    }

    public Response toResponse(CommunityExistsException e) {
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
        log.error("API error", e);
        return Response.status(status).build();
    }
}
