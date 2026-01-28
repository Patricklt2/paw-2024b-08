package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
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
    private URI user;
    private URI community;
    private List<URI> images;
    private List<String> tags;
    private URI self;

    /**
     * Create an UserArticle entity.
     */
    public JsonUserArticleDto(final UserArticle article, final UriInfo uri) {
        this(
                article.getId(),
                article.getTitle(),
                article.getBody(),
                article.getCreatedAt().toString(),
                uri.getBaseUriBuilder().path("users").path(article.getUser().getUsername()).build(),
                uri.getBaseUriBuilder().path("communities").path(article.getCommunity().getCommunity()).build(),
                article.getAttachments().stream()
                        .map(i -> uri.getBaseUriBuilder().path("images").path(i.toString()).build()).toList(),
                article.getTags().stream().map(Tag::getTag).toList(),
                uri.getBaseUriBuilder().path("articles").path(article.getId().toString()).build());
    }

    public static JsonUserArticleDto[] page(final Pagination<UserArticle> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserArticleDto(e, uri))
                .toArray(JsonUserArticleDto[]::new);
    }
}
