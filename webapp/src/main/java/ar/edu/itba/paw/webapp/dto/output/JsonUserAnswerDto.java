package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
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
    private URI meta;
    private URI user;
    private URI parent;
    private URI answers;
    private List<URI> images;
    private URI self;

    public JsonUserAnswerDto(final UserAnswer answer, final UriInfo uri) {
        this(
                answer.getId(),
                answer.getBody(),
                answer.getCreatedAt().toString(),
                uri.getBaseUriBuilder().path("answers").path(answer.getId().toString()).path("metadata").build(),
                uri.getBaseUriBuilder().path("users").path(answer.getUser().getUsername()).build(),
                uri.getBaseUriBuilder().path("threads").path(answer.getThread().getId().toString()).build(),
                uri.getBaseUriBuilder().path("answers").queryParam("answer", answer.getId()).build(),
                answer.getAttachments().stream()
                        .map(image -> uri.getBaseUriBuilder().path("images").path(image.toString()).build())
                        .toList(),
                uri.getBaseUriBuilder().path("answers").path(answer.getId().toString()).build());
    }

    public static JsonUserAnswerDto[] page(final Pagination<UserAnswer> pagination, final UriInfo uri) {
        return pagination.getContent().stream().map(e -> new JsonUserAnswerDto(e, uri))
                .toArray(JsonUserAnswerDto[]::new);
    }
}
