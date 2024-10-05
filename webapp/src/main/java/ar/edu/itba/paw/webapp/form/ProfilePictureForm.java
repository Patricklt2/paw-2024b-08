package ar.edu.itba.paw.webapp.form;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import ar.edu.itba.paw.webapp.form.constraints.UploadedFiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProfilePictureForm {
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
}
