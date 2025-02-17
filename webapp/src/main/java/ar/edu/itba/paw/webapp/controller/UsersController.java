package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.Languages;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.EmailValidationService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.config.auth.JwtTokenUtil;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.dto.input.UserDto;
import ar.edu.itba.paw.webapp.dto.input.UserSettingsDto;
import ar.edu.itba.paw.webapp.dto.input.ValidationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUriArrayDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserDto;

@Component
@Path("users")
public class UsersController {
    @Autowired
    private UserService us;

    @Autowired
    private EmailValidationService evs;

    @Autowired
    private JwtTokenUtil jwt;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response topUsers(@Min(1) @Max(100) @DefaultValue("3") @QueryParam("limit") int limit) {
        final List<URI> users = us.getAllUsersPaginatedScore(0, limit).getContent().stream()
                .map(u -> uriInfo.getAbsolutePathBuilder().path(u.getUsername()).build()).toList();

        return Response.ok(new JsonUriArrayDto(users)).cacheControl(new Cache().week()).build();
    }

    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getUser(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        return Response.ok(new JsonUserDto(user, uriInfo)).cacheControl(new Cache().day()).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response createUser(@BeanParam @Valid UserDto form) {
        final User user = us.create(form.getEmail(), form.getPassword(),
                Languages.Type.fromLanguageCode(form.getLanguage()).get());

        return Response.created(uriInfo.getAbsolutePathBuilder().path(user.getId().toString()).build())
                .entity(user.getUsername()).build();
    }

    @PATCH
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response updateUser(@BeanParam @Valid UserSettingsDto form) {
        final User user = us.getCurrentUser();

        if (user == null) {
            throw new NotFoundException("User");
        }

        if (form.getLanguage() != null) {
            us.setPreferredLanguage(user, form.getLanguage());
        }

        if (form.getImage() != null) {
            us.setUserPicture(user, form.getImage());
        }

        return Response.noContent().build();
    }

    @POST
    @Path("/validate")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response validateUser(@BeanParam @Valid ValidationDto form) {
        final EmailValidation ev = evs.findByToken(form.getToken());

        if (ev == null) {
            throw new NotFoundException("Token");
        }

        final User user = ev.getUser();

        if (!form.getUser().equals(user.getUsername())) {
            throw new NotFoundException("Token");
        }

        us.verifyUser(user);

        return Response.noContent().build();
    }

    @POST
    @Path("/login")
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response loginUser() {
        final User user = us.getCurrentUser();

        if (user == null) {
            throw new NotFoundException("User");
        }

        return Response.ok(jwt.create(user)).build();
    }
}
