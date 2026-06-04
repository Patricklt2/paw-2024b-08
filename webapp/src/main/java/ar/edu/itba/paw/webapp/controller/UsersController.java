package ar.edu.itba.paw.webapp.controller;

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
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.input.UserDto;
import ar.edu.itba.paw.webapp.dto.input.UserSettingsDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserDto;

@Component
@Path("users")
public class UsersController {
    @Autowired
    private UserService us;

    @Autowired
    private JwtTokenUtil jwt;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(JsonUserDto.LIST_TYPE)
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
            final var users = us.getUsersByRolePaginated(role, page.getStart(), page.getLimit());

            return PaginatedResponse.ok(JsonUserDto.page(users, uriInfo), users, uriInfo).build();
        }

        final var users = us.searchUsersByText(search);
        return Response.ok(JsonUserDto.page(users, uriInfo)).build();
    }

    @GET
    @Path("/{username}")
    @Produces(JsonUserDto.TYPE)
    public Response get(
            @Context Request req,
            @PathParam("username") String username) {
        final var user = us.getByUsername(username);

        final var tag = new EntityTag(user.tag());
        final var res = req.evaluatePreconditions(tag);

        return (res != null ? res : Response.ok(new JsonUserDto(user, uriInfo)))
                .cacheControl(new Cache().hour())
                .tag(tag)
                .build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(JsonUserDto.TYPE)
    public Response create(@BeanParam @Valid UserDto form) {
        final var user = us.create(form.getEmail(), form.getPassword(),
                Languages.Type.fromLanguageCode(form.getLanguage()).get());

        final var uri = uriInfo.getAbsolutePathBuilder().path(user.getId().toString()).build();
        return Response.created(uri).entity(new JsonUserDto(user, uriInfo)).build();
    }

    @POST
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response validate(@PathParam("username") String username, @BeanParam @Valid ValidationDto form) {
        final var user = us.verifyByToken(username, form.getToken());

        final var tokens = jwt.create(user);
        return Response.noContent()
                .header(Globals.SESSION_TOKEN_HEADER, tokens.session())
                .header(Globals.REFRESH_TOKEN_HEADER, tokens.refresh())
                .build();
    }

    @PATCH
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("(#form.admin != null or #form.blocked != null) ? hasAuthority(#form.admin != null ? 'ROOT_ADMIN' : 'ADMIN') : #username == authentication.principal.user.username")
    public Response update(@PathParam("username") final String username,
                            @BeanParam @Valid UserSettingsDto form) {
        final var user = us.getByUsername(username);

        if (form.getLanguage() != null) {
            us.setPreferredLanguage(user, form.getLanguage());
        }

        final var image_api_path = uriInfo.getBaseUriBuilder().path("images").build().toString();
        if (form.getImage() != null && form.getImage().startsWith(image_api_path)) {
            us.setUserPicture(user, Long.parseLong(form.getImage().substring(image_api_path.length() + 1)));
        }

        return Response.noContent().build();
    }

    @PATCH
    @Path("/{username}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("(#form.admin != null or #form.blocked != null) ? hasAuthority(#form.admin != null ? 'ROOT_ADMIN' : 'ADMIN') : #username == authentication.principal.user.username")
    public Response updateRoles(
            @PathParam("username") String username,
            @BeanParam @Valid final RoleDto form) {
        final var user = us.getByUsername(username);

        if (form.getAdmin() != null) {
            us.setAdmin(user, form.getAdmin());
        }

        if (form.getBlocked() != null) {
            us.setBlocked(user, form.getBlocked());
        }

        if (form.getLanguage() != null) {
            us.setPreferredLanguage(user, form.getLanguage());
        }

        // TODO: ...
        final var image_api_path = uriInfo.getBaseUriBuilder().path("images").build().toString();
        if (form.getImage() != null && form.getImage().startsWith(image_api_path)) {
            us.setUserPicture(user, Long.parseLong(form.getImage().substring(image_api_path.length() + 1)));
        }

        return Response.noContent().build();
    }
}
