package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotNull;

public class SelectLanguageForm {
    @NotNull
    private String language;

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
