package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.PATCH;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserService;

@Component
@Path("admins")
public class AdminsController {
    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @PATCH
    @Path("/users/{username}/admin")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response promote(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        if (user.isAdmin()) {
            us.removeAdmin(user);
            return Response.ok("removed").build();
        }

        us.makeAdmin(user);
        return Response.ok("added").build();
    }

    @PATCH
    @Path("/users/{username}/block")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response block(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        if (user.isBlocked()) {
            us.unblockUser(user);
            return Response.ok("removed").build();
        }

        us.blockUser(user);
        return Response.ok("added").build();
    }
}
