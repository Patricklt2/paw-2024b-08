package ar.edu.itba.paw.webapp.dto.output;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.UserThread;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserThreadMetaDto {
    public static final String TYPE = "application/vnd.thread.meta+json";

    private long answers;
    private boolean closed;

    public JsonUserThreadMetaDto(final UserThread thread) {
        this.answers = thread.getAnswerCount();
        this.closed = thread.isClosed();
    }

    static UriBuilder self(final UserThread thread, final UriInfo uri) {
        return JsonUserThreadDto.self(thread, uri).path("metadata");
    }
}
