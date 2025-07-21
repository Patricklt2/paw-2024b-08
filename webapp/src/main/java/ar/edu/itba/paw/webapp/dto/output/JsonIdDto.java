package ar.edu.itba.paw.webapp.dto.output;

import ar.edu.itba.paw.models.Identified;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonIdDto {
    private long id;

    public JsonIdDto(final Identified<Long> o) {
        this.id = o.getId();
    }
}
