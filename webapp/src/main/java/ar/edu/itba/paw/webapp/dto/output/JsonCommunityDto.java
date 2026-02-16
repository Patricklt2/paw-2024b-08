package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonCommunityDto {
    public static final String TYPE = "application/vnd.community+json";
    public static final String LIST_TYPE = "application/vnd.community.list+json";

    private String name;
    private String description;
    private List<String> tags;
    private CommunityLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class CommunityLinksDto extends BaseLinksDto {
        private URI meta;
        private URI admin;
        private URI image;
        private URI threads;
        private URI articles;
        private URI subscriptions;

        public CommunityLinksDto(final URI self, final URI threads, final URI image, final URI articles, final URI meta,
                final URI admin, final URI subscriptions) {
            super(self);
            this.threads = threads;
            this.image = image;
            this.articles = articles;
            this.meta = meta;
            this.admin = admin;
            this.subscriptions = subscriptions;
        }
    }

    public JsonCommunityDto(final Community community, final UriInfo uri) {
        this.name = community.getCommunity();
        this.description = community.getDescription();
        this.tags = community.getTags().stream().map(Tag::getTag).toList();
        this.links = new CommunityLinksDto(
                uri.getBaseUriBuilder().path("communities").path(this.name).build(),
                uri.getBaseUriBuilder().path("threads").queryParam("community", this.name).build(),
                community.getCommunityPicture() != null
                        ? uri.getBaseUriBuilder().path("images").path(community.getCommunityPicture().toString())
                                .build()
                        : null,
                uri.getBaseUriBuilder().path("articles").queryParam("community", this.name).build(),
                uri.getBaseUriBuilder().path("communities").path(this.name).path("metadata").build(),
                uri.getBaseUriBuilder().path("users").path(community.getCreator().getUsername()).build(),
                uri.getBaseUriBuilder().path("communities").path(this.name).path("subscriptions").build());
    }

    public static JsonCommunityDto[] page(final Pagination<Community> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonCommunityDto(e, uri))
                .toArray(JsonCommunityDto[]::new);
    }
}
