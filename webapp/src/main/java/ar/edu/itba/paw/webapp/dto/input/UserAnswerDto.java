package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class UserAnswerDto {
    @NotBlank
    @Pattern(regexp = "^(thread|answer)$")
    @FormDataParam("type")
    private String type;

    @Min(0)
    @FormDataParam("id")
    private long id;

    @NotBlank
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("body")
    private String body;
}
