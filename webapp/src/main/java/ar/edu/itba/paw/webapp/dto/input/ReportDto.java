package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class ReportDto {
    @FormDataParam("id")
    private long id;

    @NotBlank
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("body")
    private String body;
}
