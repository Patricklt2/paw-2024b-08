package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserAnswer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserAnswerDto {
    public static final String TYPE = "application/vnd.answer+json";
    public static final String LIST_TYPE = "application/vnd.answer.list+json";

    private long id;
    private String body;
    private String created_at;
    private UserAnswerLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class UserAnswerLinksDto extends BaseLinksDto {
        private URI meta;
        private URI user;
        private URI parent;
        private URI upvote;
        private URI answers;
        private List<URI> images;

        public UserAnswerLinksDto(final URI meta, final URI user, final URI parent, final URI upvote,
                final URI answers, final List<URI> images, final URI self) {
            super(self);
            this.meta = meta;
            this.user = user;
            this.parent = parent;
            this.upvote = upvote;
            this.answers = answers;
            this.images = images;
        }
    }

    public JsonUserAnswerDto(final UserAnswer answer, final UriInfo uri) {
        this(
                answer.getId(),
                answer.getBody(),
                DateTimeFormatter.ISO_INSTANT.format(answer.getCreatedAt().toInstant()),
                new UserAnswerLinksDto(
                        uri.getBaseUriBuilder().path("answers").path(answer.getId().toString()).path("metadata")
                                .build(),
                        uri.getBaseUriBuilder().path("users").path(answer.getUser().getUsername()).build(),
                        uri.getBaseUriBuilder().path("threads").path(answer.getThread().getId().toString()).build(),
                        uri.getBaseUriBuilder().path("answers").path(answer.getId().toString()).path("upvote").build(),
                        uri.getBaseUriBuilder().path("answers").queryParam("answer", answer.getId()).build(),
                        answer.getAttachments().stream()
                                .map(image -> uri.getBaseUriBuilder().path("images").path(image.toString()).build())
                                .toList(),
                        uri.getBaseUriBuilder().path("answers").path(answer.getId().toString()).build()));
    }

    public static JsonUserAnswerDto[] page(final Pagination<UserAnswer> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserAnswerDto(e, uri))
                .toArray(JsonUserAnswerDto[]::new);
    }
}
