package ar.edu.itba.paw.webapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;

@ControllerAdvice
public class UserController {
    private final UserService us;

    @Autowired
    public UserController(final UserService us) {
        this.us = us;
    }

    @ModelAttribute(name = "user_data", binding = false)
    public User getLoggedUser() {
        return us.getCurrentUser().orElse(null);
    }

    @ModelAttribute(name = "isAdmin", binding = false)
    public boolean isLoggedUserAdmin() {
        User user = getLoggedUser();

        return user != null && user.isAdmin();
    }
}
