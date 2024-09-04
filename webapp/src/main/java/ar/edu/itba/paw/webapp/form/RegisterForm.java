package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.constraints.FieldMatch;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@FieldMatch(first = "password", second = "passwordConfirmation")
public class RegisterForm {

    @NotNull
    @NotEmpty
    @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$")
    @Size(max=255)
    private String email;

    @NotNull
    @NotEmpty
    @Size(max=255, min = 8)
    private String password;

    @NotNull
    @NotEmpty
    @Size(max=255, min = 8)
    private String passwordConfirmation;

    public @NotNull @NotEmpty @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$") @Size(max = 255) String getEmail() {
        return email;
    }

    public void setEmail(@NotNull @NotEmpty @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$") @Size(max = 255) String email) {
        this.email = email;
    }

    public @NotNull @NotEmpty @Size(max = 255, min = 8) String getPassword() {
        return password;
    }

    public void setPassword(@NotNull @NotEmpty @Size(max = 255, min = 8) String password) {
        this.password = password;
    }

    public @NotNull @NotEmpty @Size(max = 255, min = 8) String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(@NotNull @NotEmpty @Size(max = 255, min = 8) String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }
}
