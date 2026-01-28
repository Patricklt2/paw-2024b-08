package ar.edu.itba.paw.webapp.dto.output;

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
}
