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
    private String name;
    private String description;
    private List<String> tags;
    private URI meta;
    private URI admin;
    private URI image;

    public JsonCommunityDto(final Community community, final UriInfo uri) {
        this.name = community.getCommunity();
        this.description = community.getDescription();
        this.tags = community.getTags().stream().map(Tag::getTag).toList();
        this.meta = uri.getBaseUriBuilder().path("communities").path(community.getCommunity()).path("metadata").build();
        this.admin = uri.getBaseUriBuilder().path("users").path(community.getCreator().getUsername()).build();

        if (community.getCommunityPicture() != null) {
            this.image = uri.getBaseUriBuilder()
                    .path("images")
                    .path(community.getCommunityPicture().toString())
                    .build();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Paged {
        private List<JsonCommunityDto> results;

        public static List<JsonCommunityDto> build(final Pagination<Community> pagination, final UriInfo uri) {
            return pagination.getContent().stream().map(e -> new JsonCommunityDto(e, uri)).toList();
        }
    }
}
