package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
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
    private long id;
    private String title;
    private String body;
    private String created_at;
    private URI meta;
    private URI user;
    private URI community;
    private URI correct;
    private List<URI> images;
    private List<String> tags;

    public JsonUserThreadDto(final UserThread thread, final UriInfo uri) {
        this.id = thread.getId();
        this.title = thread.getTitle();
        this.body = thread.getBody();
        this.created_at = thread.getCreatedAt().toString();
        this.meta = uri.getBaseUriBuilder().path("threads").path(thread.getId().toString()).path("metadata").build();
        this.tags = thread.getTags().stream().map(Tag::getTag).toList();

        this.user = uri.getBaseUriBuilder().path("users").path(thread.getUser().getUsername()).build();

        if (thread.getCommunity() != null) {
            this.community = uri.getBaseUriBuilder().path("communities").path(thread.getCommunity().getCommunity())
                    .build();
        }

        if (thread.getCorrect() != null) {
            this.correct = uri.getBaseUriBuilder().path("answers").path(thread.getCorrect().getId().toString()).build();
        }

        this.images = thread.getAttachments().stream()
                .map(i -> uri.getBaseUriBuilder().path("images").path(i.toString()).build()).toList();
    }

    @Getter
    @Setter
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Paged {
        private List<JsonUserThreadDto> results;

        public Paged(final Pagination<UserThread> pagination, final UriInfo uri) {
            this.results = pagination.getContent().stream().map(e -> new JsonUserThreadDto(e, uri)).toList();
        }
    }
}
