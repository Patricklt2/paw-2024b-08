package ar.edu.itba.paw.webapp.form.constraints;

import org.springframework.web.multipart.MultipartFile;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;

public class UploadedFilesValidator implements ConstraintValidator<UploadedFiles, List<MultipartFile>> {
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of("image/jpeg", "image/png",
            "application/octet-stream");

    private boolean required;
    private int maxFiles;

    @Override
    public void initialize(UploadedFiles constraint) {
        this.required = constraint.required();
        this.maxFiles = constraint.maxFiles();
    }

    @Override
    public boolean isValid(List<MultipartFile> files, ConstraintValidatorContext context) {
        if (files == null || files.isEmpty()) {
            return !required;
        }

        if (files.size() > maxFiles) {
            return false;
        }

        return files.stream().allMatch(this::isValidFile);
    }

    private boolean isValidFile(MultipartFile file) {
        // Lazy content type validation, service will do a more robust validations
        // "application/octet-stream" is allowed ONLY IF the file size is 0
        final String type = file.getContentType();
        return ALLOWED_CONTENT_TYPES.contains(type)
                && file.getSize() <= (!"application/octet-stream".equals(type) ? 1024 * 1024 * 10 : 0);
    }
}
