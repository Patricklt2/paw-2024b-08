package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseLinksDto {
    private URI self;
}
