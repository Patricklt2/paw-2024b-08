package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.constraints.UploadedFiles;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReportForm {
    @NotBlank
    @Size(max = 255)
    private String reportBody;

    public String getReportBody() {
        return reportBody;
    }

    public void setReportBody(String reportBody) {
        this.reportBody = reportBody;
    }
}
