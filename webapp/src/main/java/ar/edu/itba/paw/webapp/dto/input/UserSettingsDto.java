package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class UserSettingsDto {
    @Size(min = 2, max = 2)
    @FormDataParam("language")
    private String language;

    @Min(0)
    @FormDataParam("image")
    private Long image;
}
