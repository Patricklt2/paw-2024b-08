package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.models.Tag;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class CreateThreadForm {

    @NotEmpty
    @NotNull
    @Size(max=255)
    private String title;

    @NotEmpty
    @NotNull
    @Size(max=1023)
    private String body;

    @NotEmpty
    @NotNull
    private List<String> tags = new ArrayList<>();

    public void setTags(@NotEmpty @NotNull List<String> tags) {
        this.tags = tags;
    }

    public void setBody(@NotEmpty @NotNull @Size(max = 256) String body) {
        this.body = body;
    }

    public void setTitle(@NotEmpty @NotNull @Size(max = 32) String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public List<String> getTags() {
        return tags;
    }

}
