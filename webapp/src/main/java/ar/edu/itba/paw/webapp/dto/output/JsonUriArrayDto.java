package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonUriArrayDto {
    private List<URI> results;
}
