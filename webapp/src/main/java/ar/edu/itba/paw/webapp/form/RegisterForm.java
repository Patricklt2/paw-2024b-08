package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.constraints.FieldMatch;
import ar.edu.itba.paw.webapp.form.constraints.UniqueEmail;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@FieldMatch(first = "password", second = "passwordConfirmation")
public class RegisterForm {
    @NotNull
    @NotEmpty
    @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$", message = "{forms.register.email.Email}")
    @Size(max = 256, min = 8)
    @UniqueEmail
    private String email;

    @NotNull
    @NotEmpty
    @Size(max = 256, min = 8)
    private String password;

    @NotNull
    @NotEmpty
    @Size(max = 256, min = 8)
    private String passwordConfirmation;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }
}
