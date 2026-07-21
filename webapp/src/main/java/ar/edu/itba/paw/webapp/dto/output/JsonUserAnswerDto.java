package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.ws.rs.core.UriBuilder;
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
        private String upvote;
        private URI answers;
        private List<URI> images;

        public UserAnswerLinksDto(final URI meta, final URI user, final URI parent, final String upvote,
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
                        JsonUserAnswerMetaDto.self(answer, uri).build(),
                        JsonUserDto.self(answer.getUser(), uri).build(),
                        JsonUserThreadDto.self(answer.getThread(), uri).build(),
                        JsonUserAnswerDto.upvotes(answer, uri).toTemplate(),
                        JsonUserAnswerDto.answers(answer, uri).build(),
                        answer.getAttachments().stream()
                                .map(image -> JsonImageDto.self(image, uri).build())
                                .toList(),
                        JsonUserAnswerDto.self(answer, uri).build()));
    }

    public static JsonUserAnswerDto[] page(final Pagination<UserAnswer> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserAnswerDto(e, uri))
                .toArray(JsonUserAnswerDto[]::new);
    }

    static UriBuilder base(final UriInfo uri) {
        return uri.getBaseUriBuilder().path("answers");
    }

    static String template(final UriInfo uri) {
        return JsonUserAnswerDto.base(uri).toTemplate() + "{/id}{?start,limit,thread,answer,order}";
    }

    static UriBuilder self(final UserAnswer answer, final UriInfo uri) {
        return JsonUserAnswerDto.base(uri).path(answer.getId().toString());
    }

    private static UriBuilder upvotes(final UserAnswer answer, final UriInfo uri) {
        return JsonUserAnswerDto.self(answer, uri)
                .path("upvote")
                .queryParam("username", "{username}");
    }

    private static UriBuilder answers(final UserAnswer answer, final UriInfo uri) {
        return JsonUserAnswerDto.base(uri).queryParam("answer", answer.getId());
    }
}
