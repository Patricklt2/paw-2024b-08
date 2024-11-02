package ar.edu.itba.paw.webapp.form;

import java.io.IOException;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import ar.edu.itba.paw.webapp.form.constraints.UploadedFiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CreateThreadForm {
    @NotEmpty
    @NotNull
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    private String title;

    @NotEmpty
    @NotNull
    @Size(max = 1024, message = "{javax.validation.constraints.Size.max}")
    private String body;

    @NotEmpty
    @NotNull
    @Size(max = 10, message = "{javax.validation.constraints.Size.max}")
    private List<String> tags = new ArrayList<>();

    @Size(max = 10, message = "{javax.validation.constraints.Size.max}")
    private String community;

    @UploadedFiles
    private List<MultipartFile> attachments = new ArrayList<>();

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAttachments(List<MultipartFile> attachments) {
        this.attachments = attachments.stream().filter(e -> !"application/octet-stream".equals(e.getContentType()))
                .toList();
    }

    public List<MultipartFile> getAttachments() {
        return attachments;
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

    public String getCommunity() { return community; }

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
}
