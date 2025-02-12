package ar.edu.itba.paw.webapp.controller;

import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {
    @Override
    public Response toResponse(ConstraintViolationException e) {
        log.error("Validation error", e);

        StringBuilder msg = new StringBuilder();
        e.getConstraintViolations().forEach(v -> {
            String variable = "Unknown";
            for (Path.Node name : v.getPropertyPath()) {
                // Skip the class path, if any
                variable = name.getName();
            }

            msg.append(variable).append(" ").append(v.getMessage()).append("\n");
            // msg.append("Invalid ").append(variable).append("\n");
        });

        return Response.status(Status.BAD_REQUEST).entity(msg.toString()).build();
    }
}
