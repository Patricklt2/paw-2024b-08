package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class LoginForm {

    @NotNull
    @NotEmpty
    @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$")
    @Size(max = 255)
    private String email;

    @NotNull
    @NotEmpty
    @Size(max=255, min = 8)
    private String password;

    public @NotNull @NotEmpty @Email(regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@itba\\.edu\\.ar$") @Size(max = 255) String getEmail() {
        return email;
    }

    public @NotNull @NotEmpty @Size(max = 255, min = 8) String getPassword() {
        return password;
    }
}
