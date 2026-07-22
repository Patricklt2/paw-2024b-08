package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserArticle;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class JsonUserArticleDto {
    public static final String TYPE = "application/vnd.article+json";
    public static final String LIST_TYPE = "application/vnd.article.list+json";

    private Long id;
    private String title;
    private String body;
    private String created_at;
    private UserArticleLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class UserArticleLinksDto extends BaseLinksDto {
        private URI user;
        private URI community;
        private List<URI> images;
        private List<URI> tags;

        public UserArticleLinksDto(URI user, URI community, List<URI> images, List<URI> tags, URI self) {
            super(self);
            this.user = user;
            this.community = community;
            this.images = images;
            this.tags = tags;
        }
    }

    /**
     * Create an UserArticle entity.
     */
    public JsonUserArticleDto(final UserArticle article, final UriInfo uri) {
        this(
                article.getId(),
                article.getTitle(),
                article.getBody(),
                DateTimeFormatter.ISO_INSTANT.format(article.getCreatedAt().toInstant()),
                new UserArticleLinksDto(
                        JsonUserDto.self(article.getUser(), uri).build(),
                        JsonCommunityDto.self(article.getCommunity(), uri).build(),
                        article.getAttachments().stream()
                                .map(image -> JsonImageDto.self(image, uri).build())
                                .toList(),
                        article.getTags().stream()
                                .map(tag -> JsonTagDto.self(tag, uri).build())
                                .toList(),
                        JsonUserArticleDto.self(article, uri).build()));
    }

    public static JsonUserArticleDto[] page(final Pagination<UserArticle> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserArticleDto(e, uri))
                .toArray(JsonUserArticleDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("articles");
    }

    static String template(final UriInfo uri) {
        return JsonUserArticleDto.base(uri).toTemplate() + "{/id}{?start,limit,community,order}";
    }

    static UriBuilder self(final UserArticle article, final UriInfo uri) {
        return JsonUserArticleDto.base(uri).path(article.getId().toString());
    }
}
