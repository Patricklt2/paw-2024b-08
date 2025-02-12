package ar.edu.itba.paw.webapp.dto.input;

import java.util.Optional;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Getter;

@Getter
public class UserSettingsDto {
    private Optional<@NotBlank @Size(min = 2, max = 2) String> language;
    private Optional<@Min(0) Long> image;
}
