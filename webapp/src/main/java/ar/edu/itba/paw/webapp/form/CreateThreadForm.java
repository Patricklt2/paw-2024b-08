package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Tag;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

public class CreateThreadForm {

    @NotEmpty
    @NotNull
    @Size(max=32)
    private String title;

    @NotEmpty
    @NotNull
    @Size(max=256)
    private String body;

    @NotEmpty
    @NotNull
    private List<Tag> tags;


    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public List<Tag> getTags() {
        return tags;
    }

}
