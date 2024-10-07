package ar.edu.itba.paw.webapp.form;

import java.io.IOException;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.web.multipart.MultipartFile;

import ar.edu.itba.paw.webapp.form.constraints.UploadedFiles;

public class AnswerForm {
    @NotBlank
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    private String body;

    @UploadedFiles
    private List<MultipartFile> attachments = new ArrayList<>();

    // Getters and Setters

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

    public void setAttachments(List<MultipartFile> attachments) {
        this.attachments = attachments.stream().filter(e -> !"application/octet-stream".equals(e.getContentType()))
                .toList();
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
