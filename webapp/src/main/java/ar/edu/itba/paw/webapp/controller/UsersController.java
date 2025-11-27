package ar.edu.itba.paw.webapp.controller;

import java.net.URI;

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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.Languages;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.EmailValidationService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.Globals;
import ar.edu.itba.paw.webapp.config.auth.JwtTokenUtil;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.input.RoleDto;
import ar.edu.itba.paw.webapp.dto.input.UserDto;
import ar.edu.itba.paw.webapp.dto.input.UserSettingsDto;
import ar.edu.itba.paw.webapp.dto.input.ValidationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonFullUserDto;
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
    @PreAuthorize("#top > 0 or hasAuthority('ADMIN')")
    public Response list(
            @BeanParam @Valid PaginationDto page,
            @Min(0) @Max(10) @DefaultValue("0") @QueryParam("top") int top,
            @DefaultValue("_") @QueryParam("filter") final String role,
            @DefaultValue("") @QueryParam("search") String search) {
        if (top > 0) {
            final var users = us.getAllUsersPaginatedScore(0, top);
            return Response.ok(JsonUserDto.page(users, uriInfo))
                    .cacheControl(new Cache().day())
                    .build();
        }

        if (search.isBlank()) {
            final Pagination<User> users = switch (role) {
                case "blocked" -> us.getAllBlockedUsersPaginated(page.getStart(), page.getLimit());
                default -> us.getAllUsersPaginated(page.getStart(), page.getLimit());
            };

            return PaginatedResponse.ok(JsonFullUserDto.page(users, uriInfo), users, uriInfo).build();
        }

        final var users = us.searchUsersByText(search);
        return Response.ok(JsonFullUserDto.page(users, uriInfo)).build();
    }

    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response get(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        return Response.ok(new JsonUserDto(user, uriInfo)).cacheControl(new Cache().hour()).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response create(@BeanParam @Valid UserDto form) {
        final User user = us.create(form.getEmail(), form.getPassword(),
                Languages.Type.fromLanguageCode(form.getLanguage()).get());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(user.getId().toString()).build();
        return Response.created(uri).entity(new JsonUserDto(user, uriInfo)).build();
    }

    @POST
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response validate(@PathParam("username") String username, @BeanParam @Valid ValidationDto form) {
        final EmailValidation ev = evs.findByToken(form.getToken());

        if (ev == null) {
            throw new NotFoundException("Token");
        }

        final User user = ev.getUser();

        if (!username.equals(user.getUsername())) {
            throw new NotFoundException("Token");
        }

        us.verifyUser(user);

        final JwtTokenUtil.Create tokens = jwt.create(user);
        return Response.noContent()
                .header(Globals.SESSION_TOKEN_HEADER, tokens.session())
                .header(Globals.REFRESH_TOKEN_HEADER, tokens.refresh())
                .build();
    }

    @PATCH
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response update(@BeanParam @Valid UserSettingsDto form) {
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

    @PATCH
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response roles(
            @PathParam("username") String username,
            @BeanParam @Valid final RoleDto form) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        switch (form.getRole()) {
            case "admin" -> us.makeAdmin(user);
            case "unadmin" -> us.removeAdmin(user);
            case "block" -> us.blockUser(user);
            case "unblock" -> us.unblockUser(user);
        }

        return Response.ok(form.getRole().startsWith("un") ? "removed" : "added").build();
    }
}
