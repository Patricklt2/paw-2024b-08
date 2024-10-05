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
        if (files == null) {
            return !required;
        }

        files = filterFiles(files);
        if (files.isEmpty()) {
            return !required;
        }

        if (files.size() > maxFiles) {
            return false;
        }

        return files.stream().allMatch(this::isValidFile);
    }

    private boolean isValidFile(MultipartFile file) {
        final String type = file.getContentType();
        return ALLOWED_CONTENT_TYPES.contains(type) && file.getSize() <= 1024 * 1024 * 10;
    }

    private List<MultipartFile> filterFiles(List<MultipartFile> files) {
        return files.stream().filter(e -> !"application/octet-stream".equals(e.getContentType())).toList();
    }
}
