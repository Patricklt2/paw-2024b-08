package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.Min;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class UserThreadSettingsDto {
    @Min(0)
    @FormDataParam("correct")
    private Long correct;

    @FormDataParam("closed")
    private String closed;
}
