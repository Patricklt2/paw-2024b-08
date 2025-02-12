package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class UserDto {
    @Email
    @Pattern(regexp = ".+@itba\\.edu\\.ar$")
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("email")
    private String email;

    @NotBlank
    @Size(min = 8, max = 256)
    @FormDataParam("password")
    private String password;

    @NotBlank
    @Size(min = 2, max = 2)
    @FormDataParam("language")
    private String language;
}
