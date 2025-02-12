package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.NotBlank;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class ValidationDto {
    @NotBlank
    @FormDataParam("token")
    private String token;

    @NotBlank
    @FormDataParam("user")
    private String user;
}
