package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class RoleDto {
    @FormDataParam("admin")
    private Boolean admin;

    @FormDataParam("blocked")
    private Boolean blocked;
}
