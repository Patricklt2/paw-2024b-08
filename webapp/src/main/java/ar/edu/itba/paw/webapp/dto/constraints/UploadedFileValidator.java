package ar.edu.itba.paw.webapp.dto.constraints;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UploadedFileValidator implements ConstraintValidator<UploadedFile, FormDataContentDisposition> {
    private boolean required;

    @Override
    public void initialize(UploadedFile constraint) {
        this.required = constraint.required();
    }

    @Override
    public boolean isValid(FormDataContentDisposition file, ConstraintValidatorContext context) {
        if (file == null) {
            return !required;
        }

        return file.getSize() <= 1024 * 1024 * 10;
    }
}
