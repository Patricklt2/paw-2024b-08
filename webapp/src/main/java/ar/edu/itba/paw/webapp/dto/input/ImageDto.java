package ar.edu.itba.paw.webapp.dto.input;

import java.io.IOException;
import java.io.InputStream;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import ar.edu.itba.paw.webapp.dto.constraints.UploadedFile;

public class ImageDto {
    @FormDataParam("image")
    private InputStream image;

    @UploadedFile
    @FormDataParam("image")
    private FormDataContentDisposition fd;

    public void setImage(InputStream image, FormDataContentDisposition fd) {
        this.image = image;
        this.fd = fd;
    }

    public byte[] getImage() {
        try {
            return image.readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }

    public FormDataContentDisposition getDisposition() {
        return fd;
    }

    public void close() {
        try {
            image.close();
        } catch (IOException e) {
        }
    }
}
