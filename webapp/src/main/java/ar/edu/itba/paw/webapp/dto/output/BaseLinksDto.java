package ar.edu.itba.paw.webapp.dto.output;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.net.URI;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseLinksDto {
    private URI self;
}