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
    private URI meta;
    private URI admin;
    private URI image;
    private URI threads;
    private URI articles;
    private URI self;

    public JsonCommunityDto(final Community community, final UriInfo uri) {
        this.name = community.getCommunity();
        this.description = community.getDescription();
        this.tags = community.getTags().stream().map(Tag::getTag).toList();
        this.meta = uri.getBaseUriBuilder().path("communities").path(this.name).path("metadata").build();
        this.admin = uri.getBaseUriBuilder().path("users").path(community.getCreator().getUsername()).build();

        if (community.getCommunityPicture() != null) {
            this.image = uri.getBaseUriBuilder()
                    .path("images")
                    .path(community.getCommunityPicture().toString())
                    .build();
        }

        this.threads = uri.getBaseUriBuilder().path("threads").queryParam("community", this.name).build();
        this.articles = uri.getBaseUriBuilder().path("articles").queryParam("community", this.name).build();
        this.self = uri.getBaseUriBuilder().path("communities").path(this.name).build();
    }

    public static JsonCommunityDto[] page(final Pagination<Community> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonCommunityDto(e, uri))
                .toArray(JsonCommunityDto[]::new);
    }
}
