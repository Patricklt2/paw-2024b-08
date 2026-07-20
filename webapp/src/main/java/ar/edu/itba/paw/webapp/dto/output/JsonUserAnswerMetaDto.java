package ar.edu.itba.paw.webapp.dto.output;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.UserAnswer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserAnswerMetaDto {
    public static final String TYPE = "application/vnd.answer.meta+json";

    private long upvotes;
    private long answers;

    public JsonUserAnswerMetaDto(final UserAnswer answer) {
        this.upvotes = answer.getVotesCount();
        this.answers = answer.getReplyCount();
    }

    static UriBuilder self(final UserAnswer answer, final UriInfo uri) {
        return JsonUserAnswerDto.self(answer, uri).path("metadata");
    }
}
