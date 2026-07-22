package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Tag;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonTagDto {
    public static final String TYPE = "application/vnd.tag+json";
    public static final String LIST_TYPE = "application/vnd.tag.list+json";

    private String tag;
    private TagLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class TagLinksDto extends BaseLinksDto {
        private String threads;

        public TagLinksDto(String threads, URI self) {
            super(self);
            this.threads = threads;
        }
    }

    public JsonTagDto(final Tag tag, final UriInfo uri) {
        this(
                tag.getTag(),
                new TagLinksDto(
                        JsonTagDto.threads(tag, uri),
                        JsonTagDto.self(tag, uri).build()));
    }

    public static JsonTagDto[] page(final List<Tag> tags, final UriInfo uri) {
        return tags.stream().map(e -> new JsonTagDto(e, uri)).toArray(JsonTagDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("tags");
    }

    static String template(final UriInfo uri) {
        return JsonTagDto.base(uri).toTemplate() + "{/tag}{?trending}";
    }

    static UriBuilder self(final Tag tag, final UriInfo uri) {
        return JsonTagDto.base(uri).path(tag.getTag());
    }

    private static String threads(final Tag tag, final UriInfo uri) {
        return JsonUserThreadDto.base(uri).queryParam("filter", "{filter}").build(tag.getTag())
                + "{&start,limit}";
    }
}
