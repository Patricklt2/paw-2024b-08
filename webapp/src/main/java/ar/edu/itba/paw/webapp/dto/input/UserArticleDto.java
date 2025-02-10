package ar.edu.itba.paw.webapp.dto.input;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

import org.glassfish.jersey.media.multipart.FormDataParam;

import lombok.Getter;

@Getter
public class UserArticleDto {
    @NotBlank
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("title")
    private String title;

    @NotBlank
    @Size(max = 4096, message = "{javax.validation.constraints.Size.max}")
    @FormDataParam("body")
    private String body;

    @NotEmpty
    @Size(max = 10, message = "{javax.validation.constraints.Size.max.tags}")
    @FormDataParam("tags")
    private List<String> tags;

    @NotBlank
    @FormDataParam("community")
    private String community;
}
