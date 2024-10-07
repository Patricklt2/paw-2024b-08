package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UserForm {
    @NotBlank
    @Size(max = 256, min = 8)
    @Pattern(regexp = "[a-zA-Z]+@itba\\.edu\\.ar")
    private String email;

    @NotBlank
    @Size(max = 256, min = 8)
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String username) {
        this.email = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
