package ar.edu.itba.paw.webapp.controller;

import java.util.Optional;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.EmailValidationService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetailsService;
import ar.edu.itba.paw.webapp.form.LoginForm;
import ar.edu.itba.paw.webapp.form.RegisterForm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;

import ar.edu.itba.paw.models.Roles;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class AuthController {
    private final UserService us;
    private final EmailValidationService es;
    private final WebUserDetailsService wuds;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(final UserService us, final EmailValidationService es, final WebUserDetailsService wuds,
            final PasswordEncoder passwordEncoder) {
        this.us = us;
        this.es = es;
        this.wuds = wuds;
        this.passwordEncoder = passwordEncoder;
    }

    @RequestMapping(path = "/register", method = RequestMethod.GET)
    public ModelAndView registerUser(@ModelAttribute("register") RegisterForm form, BindingResult errors) {
        if (us.getCurrentUser().isPresent()) {
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("register");
    }

    @RequestMapping(path = "/verify/{token}", method = RequestMethod.GET)
    public ModelAndView verifyUser(@PathVariable String token) {
        Optional<EmailValidation> val = es.findByToken(token);

        if (val.isPresent()) {
            us.setUserRole(val.get().getId(), Roles.USER);
            es.deleteById(val.get().getId());

            Optional<User> user = us.getCurrentUser();

            if (user.isEmpty()) {
                return new ModelAndView("redirect:/login");
            }

            SecurityContextHolder.getContext().setAuthentication(null);

            WebUserDetails details = wuds.loadUserByUsername(user.get().getEmail());
            UsernamePasswordAuthenticationToken session_token = new UsernamePasswordAuthenticationToken(details, null,
                    details.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(session_token);

            return new ModelAndView("redirect:/?verified");
        } else {
            return new ModelAndView("redirect:/error404");
        }
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView registerUserPost(@Valid @ModelAttribute("register") RegisterForm form, BindingResult errors) {
        if (errors.hasErrors() || !form.getPassword().equals(form.getPasswordConfirmation())) {
            return registerUser(form, errors); // TODO agregar mensaje de error
        }

        String pswd = form.getPassword();

        User user = us.create(form.getEmail(), pswd);

        WebUserDetails details = wuds.getWebUserDetails(user, passwordEncoder.encode(pswd));
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(details, null,
                details.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(token);

        return new ModelAndView("redirect:/?registered");
    }

    @RequestMapping(path = "/login", method = RequestMethod.GET)
    public ModelAndView loginUser(@ModelAttribute("login") LoginForm form, BindingResult errors) {
        if (us.getCurrentUser().isPresent()) {
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("login");
    }

    @RequestMapping("/logout")
    public ModelAndView requestMethodName() {
        SecurityContextHolder.getContext().setAuthentication(null);
        return new ModelAndView("redirect:/");
    }
}
