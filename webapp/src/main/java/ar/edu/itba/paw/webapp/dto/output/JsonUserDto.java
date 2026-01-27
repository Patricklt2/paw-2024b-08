package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;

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
    private String email;
    private String language;
    private long rank;
    private URI image;
    private URI threads;
    private URI self;

    public JsonUserDto(final User user, final UriInfo uri) {
        this.email = user.getEmail();
        this.language = user.getLanguage().toString();
        this.rank = user.getPosition();

        if (user.getProfilePicture() != null) {
            this.image = uri.getBaseUriBuilder().path("images").path(user.getProfilePicture().toString()).build();
        }

        this.threads = uri.getBaseUriBuilder().path("answers").queryParam("user", user.getUsername()).build();
        this.self = uri.getBaseUriBuilder().path("users").path(user.getUsername()).build();
    }

    public static JsonUserDto[] page(final Pagination<User> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserDto(e, uri)).toArray(JsonUserDto[]::new);
    }
}
