package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

public class AnswerForm {

    @NotBlank
    @NotNull
    @Size(max=255)
    private String body;

    @NotNull
    private List<byte[]> attachments;

    public List<byte[]> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<byte[]> attachments) {
        this.attachments = attachments;
    }

    public @NotBlank @NotNull @Size(max = 255) String getBody() {
        return body;
    }

    public void setBody(@NotBlank @NotNull @Size(max = 255) String body) {
        this.body = body;
    }
}
