package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserDto {
    public static final String TYPE = "application/vnd.user+json";
    public static final String LIST_TYPE = "application/vnd.user.list+json";

    private String email;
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
        private URI threads;
        private URI image;

        public UserLinksDto(URI self, URI threads, URI image) {
            super(self);
            this.threads = threads;
            this.image = image;
        }
    }

    public JsonUserDto(final User user, final UriInfo uri) {
        this.email = user.getEmail();
        this.username = user.getUsername();
        this.language = user.getLanguage().toString();
        this.rank = user.getPosition();
        this.admin = user.isAdmin() || user.isRootAdmin();
        this.blocked = user.isBlocked();

        URI self = uri.getBaseUriBuilder().path("users").path(this.username).build();
        URI threads = uri.getBaseUriBuilder().path("threads").queryParam("user", this.username).build();
        URI image = user.getProfilePicture() != null
                ? uri.getBaseUriBuilder().path("images").path(user.getProfilePicture().toString()).build()
                : null;

        this.links = new UserLinksDto(self, threads, image);
    }

    public static JsonUserDto[] page(final Pagination<User> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }

    public static JsonUserDto[] page(final List<User> users, final UriInfo uri) {
        return users.stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }
}
