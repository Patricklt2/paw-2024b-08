package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonFullUserDto {
    private String email;
    private String language;
    private long rank;
    private List<String> roles;
    private URI image;
    private URI self;

    public JsonFullUserDto(final User user, final UriInfo uri) {
        this.email = user.getEmail();
        this.language = user.getLanguage().toString();
        this.rank = user.getPosition();
        this.roles = user.getRoles().stream().map(Roles::toString).toList();

        if (user.getProfilePicture() != null) {
            this.image = uri.getBaseUriBuilder().path("images").path(user.getProfilePicture().toString()).build();
        }

        this.self = uri.getBaseUriBuilder().path("users").path(user.getUsername()).build();
    }

    public static JsonFullUserDto[] page(final Pagination<User> pagination, final UriInfo uri) {
        return page(pagination.getContent(), uri);
    }

    public static JsonFullUserDto[] page(final List<User> users, final UriInfo uri) {
        return users.stream().map(e -> new JsonFullUserDto(e, uri)).toArray(JsonFullUserDto[]::new);
    }
}
