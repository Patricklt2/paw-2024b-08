package ar.edu.itba.paw.webapp.dto.input;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class CommunityDto extends ImageDto {
    @NotBlank
    @Size(max = 32, message = "{javax.validation.constraints.Size.max}")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "{javax.validation.constraints.Pattern.community.name}")
    @FormDataParam("name")
    private String name;

    @NotBlank
    @Size(max = 1024, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("description")
    private String description;

    @NotEmpty
    @FormDataParam("tags")
    private List<String> tags;
}
