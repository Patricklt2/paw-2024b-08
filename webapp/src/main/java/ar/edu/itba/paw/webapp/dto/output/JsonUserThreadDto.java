package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserThread;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserThreadDto {
    public static final String TYPE = "application/vnd.thread+json";
    public static final String LIST_TYPE = "application/vnd.thread.list+json";

    private long id;
    private String title;
    private String body;
    private String created_at;
    private UserThreadLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class UserThreadLinksDto extends BaseLinksDto {
        private URI meta;
        private URI user;
        private String answers;
        private URI community;
        private URI correct;
        private List<URI> images;
        private List<URI> tags;

        public UserThreadLinksDto(URI meta, URI user, String answers, URI community, URI correct, List<URI> images,
                List<URI> tags, URI self) {
            super(self);
            this.meta = meta;
            this.user = user;
            this.answers = answers;
            this.community = community;
            this.correct = correct;
            this.images = images;
            this.tags = tags;
        }
    }

    public JsonUserThreadDto(final UserThread thread, final UriInfo uri) {
        this.id = thread.getId();
        this.title = thread.getTitle();
        this.body = thread.getBody();
        this.created_at = DateTimeFormatter.ISO_INSTANT
                .format(thread.getCreatedAt().toInstant());

        this.links = new UserThreadLinksDto(
                JsonUserThreadMetaDto.self(thread, uri).build(),
                JsonUserDto.self(thread.getUser(), uri).build(),
                JsonUserThreadDto.answers(thread, uri),
                thread.getCommunity() != null
                        ? JsonCommunityDto.self(thread.getCommunity(), uri).build()
                        : null,
                thread.getCorrect() != null
                        ? JsonUserAnswerDto.self(thread.getCorrect(), uri).build()
                        : null,
                thread.getAttachments().stream()
                        .map(image -> JsonImageDto.self(image, uri).build())
                        .toList(),
                thread.getTags().stream()
                        .map(tag -> JsonTagDto.self(tag, uri).build())
                        .toList(),
                JsonUserThreadDto.self(thread, uri).build());
    }

    public static JsonUserThreadDto[] page(final Pagination<UserThread> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserThreadDto(e, uri))
                .toArray(JsonUserThreadDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("threads");
    }

    static String template(final UriInfo uri) {
        return JsonUserThreadDto.base(uri).toTemplate()
                + "{/id}{?start,limit,search,filter*,user,community,order}";
    }

    static UriBuilder self(final UserThread thread, final UriInfo uri) {
        return JsonUserThreadDto.base(uri).path(thread.getId().toString());
    }

    private static String answers(final UserThread thread, final UriInfo uri) {
        return JsonUserAnswerDto.base(uri).queryParam("thread", "{thread}").build(thread.getId())
                + "{&start,limit,order}";
    }
}
