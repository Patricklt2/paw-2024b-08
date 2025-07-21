package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class RoleDto {
    @NotBlank
    @Pattern(regexp = "^((un)?admin|(un)?block)$")
    @FormDataParam("role")
    private String role;
}
