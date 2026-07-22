package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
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
    private CommunityLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class CommunityLinksDto extends BaseLinksDto {
        private URI meta;
        private URI admin;
        private URI image;
        private List<URI> tags;
        private String subscriptions;
        private String threads;
        private String articles;

        public CommunityLinksDto(final URI self, final URI image, final URI meta,
                final URI admin, final List<URI> tags, final String subscriptions, final String threads, final String articles) {
            super(self);
            this.threads = threads;
            this.image = image;
            this.articles = articles;
            this.meta = meta;
            this.admin = admin;
            this.tags = tags;
            this.subscriptions = subscriptions;
        }
    }

    public JsonCommunityDto(final Community community, final UriInfo uri) {
        this.name = community.getCommunity();
        this.description = community.getDescription();
        this.links = new CommunityLinksDto(
                JsonCommunityDto.self(community, uri).build(),
                community.getCommunityPicture() != null
                        ? JsonImageDto.self(community.getCommunityPicture(), uri).build()
                        : null,
                JsonCommunityMetaDto.self(community, uri).build(),
                JsonUserDto.self(community.getCreator(), uri).build(),
                community.getTags().stream()
                        .map(tag -> JsonTagDto.self(tag, uri).build())
                        .toList(),
                JsonCommunityDto.subscriptions(community, uri),
                JsonCommunityDto.threads(community, uri),
                JsonCommunityDto.articles(community, uri));
    }

    public static JsonCommunityDto[] page(final Pagination<Community> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonCommunityDto(e, uri))
                .toArray(JsonCommunityDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("communities");
    }

    static String template(final UriInfo uri) {
        return JsonCommunityDto.base(uri).toTemplate() + "{/name}{?start,limit}";
    }

    static UriBuilder self(final Community community, final UriInfo uri) {
        return JsonCommunityDto.base(uri).path(community.getCommunity());
    }

    private static String threads(final Community community, final UriInfo uri) {
        return JsonUserThreadDto.base(uri).queryParam("community", "{community}").build(community.getCommunity())
                + "{&start,limit,order}";
    }

    private static String articles(final Community community, final UriInfo uri) {
        return JsonUserArticleDto.base(uri).queryParam("community", "{community}").build(community.getCommunity())
                + "{&start,limit,order}";
    }

    private static String subscriptions(final Community community, final UriInfo uri) {
        return JsonCommunityDto.base(uri).path("{name}").path("subscriptions").build(community.getCommunity())
                + "{?username}";
    }
}
