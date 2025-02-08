package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.webapp.dto.constraints.UploadedFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class ImageDto {
    @UploadedFile
    private MultipartFile attachments;

    public void setAttachments(MultipartFile attachments) {
        this.attachments = attachments;
    }

    public byte[] getAttachmentsBytes() {
        try {
            return attachments.getBytes();
        } catch (IOException e) {
            return null;
        }
    }
}
