package ar.edu.itba.paw.webapp.controller.old;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;

@ControllerAdvice
public class UserControllerAdvice {
    private final UserService us;

    @Autowired
    public UserControllerAdvice(final UserService us) {
        this.us = us;
    }

    @ModelAttribute(name = "user_data", binding = false)
    public User getLoggedUser() {
        return us.getCurrentUser();
    }

    @ModelAttribute(name = "isAdmin", binding = false)
    public boolean isLoggedUserAdmin() {
        User user = getLoggedUser();

        return user != null && user.isAdmin();
    }
}
