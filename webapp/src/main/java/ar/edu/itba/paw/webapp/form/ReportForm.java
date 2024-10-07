package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

public class ReportForm {
    @NotBlank
    @NotEmpty
    @Size(max = 256, message = "{javax.validation.constraints.Size.max}")
    private String reportBody;

    public String getReportBody() {
        return reportBody;
    }

    public void setReportBody(String reportBody) {
        this.reportBody = reportBody;
    }
}
