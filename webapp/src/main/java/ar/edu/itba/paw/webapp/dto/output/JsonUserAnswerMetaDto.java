package ar.edu.itba.paw.webapp.dto.output;

import ar.edu.itba.paw.models.UserAnswer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUserAnswerMetaDto {
    private long upvotes;
    private long answers;

    public JsonUserAnswerMetaDto(final UserAnswer answer) {
        this.upvotes = answer.getVotesCount();
        // TODO: FIX! BAD BAD CODE HERE!
        this.answers = answer.getReplies().size();
    }
}
