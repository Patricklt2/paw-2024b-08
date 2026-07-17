package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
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
    private List<String> tags;
    private UserThreadLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class UserThreadLinksDto extends BaseLinksDto {
        private URI meta;
        private URI user;
        private URI answers;
        private URI community;
        private URI correct;
        private List<URI> images;

        public UserThreadLinksDto(URI meta, URI user, URI answers, URI community, URI correct, List<URI> images,
                URI self) {
            super(self);
            this.meta = meta;
            this.user = user;
            this.answers = answers;
            this.community = community;
            this.correct = correct;
            this.images = images;
        }
    }

    public JsonUserThreadDto(final UserThread thread, final UriInfo uri) {
        this.id = thread.getId();
        this.title = thread.getTitle();
        this.body = thread.getBody();
        this.created_at = DateTimeFormatter.ISO_INSTANT
                .format(thread.getCreatedAt().toInstant());
        this.tags = thread.getTags().stream().map(Tag::getTag).toList();

        this.links = new UserThreadLinksDto(
                uri.getBaseUriBuilder().path("threads").path(thread.getId().toString()).path("metadata").build(),
                uri.getBaseUriBuilder().path("users").path(thread.getUser().getUsername()).build(),
                uri.getBaseUriBuilder().path("answers").queryParam("thread", thread.getId()).build(),
                thread.getCommunity() != null
                        ? uri.getBaseUriBuilder().path("communities").path(thread.getCommunity().getCommunity()).build()
                        : null,
                thread.getCorrect() != null
                        ? uri.getBaseUriBuilder().path("answers").path(thread.getCorrect().getId().toString()).build()
                        : null,
                thread.getAttachments().stream()
                        .map(i -> uri.getBaseUriBuilder().path("images").path(i.toString()).build())
                        .toList(),
                uri.getBaseUriBuilder().path("threads").path(thread.getId().toString()).build());
    }

    public static JsonUserThreadDto[] page(final Pagination<UserThread> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserThreadDto(e, uri))
                .toArray(JsonUserThreadDto[]::new);
    }
}
