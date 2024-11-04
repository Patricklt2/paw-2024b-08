package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.constraints.UploadedFiles;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CreateCommunityForm {

    @NotEmpty
    @NotNull
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "{javax.validation.constraints.Pattern.community.name}")
    private String name;

    @NotEmpty
    @NotNull
    @Size(max = 1024, message = "{javax.validation.constraints.Size.max}")
    private String description;

    @NotEmpty
    @NotNull
    @Size(max = 10, message = "{javax.validation.constraints.Size.max}")
    private List<String> tags = new ArrayList<>();

    @UploadedFiles(maxFiles = 1, required = true)
    private List<MultipartFile> attachments = new ArrayList<>();

    public void setAttachments(List<MultipartFile> attachments) {
        this.attachments = attachments.stream().filter(e -> !"application/octet-stream".equals(e.getContentType()))
                .toList();
    }

    public List<MultipartFile> getAttachments() {
        return attachments;
    }

    public List<byte[]> getAttachmentsBytes() {
        // Imaging being able to use MultipartFile::getBytes in the map
        return attachments.stream().map(e -> {
            try {
                return e.getBytes();
            } catch (IOException ex) {
                return null;
            }
        }).filter(Objects::nonNull).toList();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
