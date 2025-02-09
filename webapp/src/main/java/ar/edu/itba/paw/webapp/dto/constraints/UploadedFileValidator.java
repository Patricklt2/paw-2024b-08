package ar.edu.itba.paw.webapp.dto.constraints;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import java.util.List;

public class UploadedFileValidator implements ConstraintValidator<UploadedFile, FormDataContentDisposition> {
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of("image/jpeg", "image/png", "image/gif");

    private boolean required;

    @Override
    public void initialize(UploadedFile constraint) {
        this.required = constraint.required();
    }

    @Override
    public boolean isValid(FormDataContentDisposition file, ConstraintValidatorContext context) {
        if (file == null || "application/octet-stream".equals(file.getType())) {
            return !required;
        }

        return ALLOWED_CONTENT_TYPES.contains(file.getType()) && file.getSize() <= 1024 * 1024 * 10;
    }
}
