package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserDto {
    public static final String TYPE = "application/vnd.user+json";
    public static final String LIST_TYPE = "application/vnd.user.list+json";

    private String email;
    private String language;
    private long rank;
    private boolean admin;
    private boolean blocked;
    private URI image;
    private URI threads;
    private URI self;

    public JsonUserDto(final User user, final UriInfo uri) {
        this.email = user.getEmail();
        this.language = user.getLanguage().toString();
        this.rank = user.getPosition();
        this.admin = user.isAdmin() || user.isRootAdmin();
        this.blocked = user.isBlocked();

        if (user.getProfilePicture() != null) {
            this.image = uri.getBaseUriBuilder().path("images").path(user.getProfilePicture().toString()).build();
        }

        this.threads = uri.getBaseUriBuilder().path("threads").queryParam("user", user.getUsername()).build();
        this.self = uri.getBaseUriBuilder().path("users").path(user.getUsername()).build();
    }

    public static JsonUserDto[] page(final Pagination<User> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }

    public static JsonUserDto[] page(final List<User> users, final UriInfo uri) {
        return users.stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }
}
