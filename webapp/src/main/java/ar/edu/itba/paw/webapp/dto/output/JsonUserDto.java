package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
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

    private String username;
    private String language;
    private long rank;
    private boolean admin;
    private boolean blocked;
    private UserLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class UserLinksDto extends BaseLinksDto {
        private URI image;
        private URI pfp;
        private String threads;

        public UserLinksDto(URI self, URI image, final URI pfp, String threads) {
            super(self);
            this.image = image;
            this.pfp = pfp;
            this.threads = threads;
        }
    }

    public JsonUserDto(final User user, final UriInfo uri) {
        this.username = user.getUsername();
        this.language = user.getLanguage().toString();
        this.rank = user.getPosition();
        this.admin = user.isAdmin() || user.isRootAdmin();
        this.blocked = user.isBlocked();

        final var self = JsonUserDto.self(user, uri).build();
        final var threads = JsonUserDto.threads(user, uri).toTemplate();
        final var image = user.getProfilePicture() != null
                ? JsonImageDto.self(user.getProfilePicture(), uri).build()
                : null;
        final var pfp = user.getProfilePicture() != null
                ? JsonImageDto.smol(user.getProfilePicture(), uri).build()
                : null;

        this.links = new UserLinksDto(self, image, pfp, threads);
    }

    public static JsonUserDto[] page(final Pagination<User> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }

    public static JsonUserDto[] page(final List<User> users, final UriInfo uri) {
        return users.stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("users");
    }

    static String template(final UriInfo uri) {
        return JsonUserDto.base(uri).toTemplate() + "{/username}{?start,limit,top,filter,search}";
    }

    static UriBuilder self(final User user, final UriInfo uri) {
        return JsonUserDto.base(uri).path(user.getUsername());
    }

    private static UriBuilder threads(final User user, final UriInfo uri) {
        return JsonUserThreadDto.base(uri).queryParam("user", user.getUsername())
                .queryParam("order", "{order}");
    }
}
