package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.EmailValidationService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;
import ar.edu.itba.paw.webapp.form.LoginForm;
import ar.edu.itba.paw.webapp.form.RegisterForm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;

import java.util.List;
import java.util.Optional;

@Controller
public class AuthController {
    private final UserService userService;
    private final EmailValidationService es;

    @Autowired
    public AuthController(final UserService userService, final EmailValidationService es) {
        this.userService = userService;
        this.es = es;
    }

    private User loggedUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();

        if (session != null && session.getPrincipal() instanceof WebUserDetails details) {
            return details.getUser();
        }

        return null;
    }

    @RequestMapping(path = "/register", method = RequestMethod.GET)
    public ModelAndView registerUser(@ModelAttribute("register") RegisterForm form) {
        User user = loggedUser();
        if (user != null) {
            return new ModelAndView("redirect:/");
        }
        return new ModelAndView("register");
    }

    @RequestMapping(path = "/verify/{token}", method = RequestMethod.GET)
    public ModelAndView verifyUser(@PathVariable String token) {
        final User user = loggedUser();

        Optional<EmailValidation> val = (user != null ? es.findById(user.getId()) : es.findByToken(token));

        if (val.isPresent()) {
            es.deleteById(val.get().getId());
            userService.setUserRole(val.get().getId(), "USER");
            return new ModelAndView("verifyUser");
        } else {

            return new ModelAndView("landing");
        }
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView registerUserPost(@Valid @ModelAttribute("register") RegisterForm form, BindingResult errors) {
        if (errors.hasErrors() || !form.getPassword().equals(form.getPasswordConfirmation())) {
            return registerUser(form); // TODO agregar mensaje de error
        }

        User user = userService.create(form.getEmail(), form.getPassword());

        WebUserDetails details = new WebUserDetails(user, form.getPassword(), List.of());
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(details, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(token);

        return new ModelAndView("redirect:/");
    }

    @RequestMapping(path = "/login", method = RequestMethod.GET)
    public ModelAndView loginUser(@ModelAttribute("login") LoginForm form) {
        Optional<User> user = userService.getCurrentUser();

        if (user.isPresent()) {
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("login");
    }
}
