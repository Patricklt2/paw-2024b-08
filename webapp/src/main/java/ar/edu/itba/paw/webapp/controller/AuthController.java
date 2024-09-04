package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.form.LoginForm;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(path="/register", method = RequestMethod.GET)
    public ModelAndView registerUser(@ModelAttribute("register") RegisterForm form) {
        return new ModelAndView("register");
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView registerUserPost(@ModelAttribute("register") RegisterForm form, BindingResult errors) {
        if( errors.hasErrors() || userService.findByEmail(form.getEmail()).isPresent() || !form.getPassword().equals(form.getPasswordConfirmation())) {
            return registerUser(form); //TODO agregar mensaje de error (y hacer que funcione)
        }

        User user = userService.findByEmail(form.getEmail()).get();


        userService.create(form.getEmail(), form.getPassword());

        //TODO login user

        return new ModelAndView("redirect:/");
    }

    @RequestMapping(path="/login", method = RequestMethod.GET)
    public ModelAndView loginUser(@ModelAttribute("login") LoginForm form) {
       return new ModelAndView("login");
    }

    @RequestMapping(path = "/login", method = RequestMethod.POST)
    public ModelAndView loginUserPost(@ModelAttribute("login") LoginForm form, BindingResult errors) {
        final Optional<User> tempUser;

        if(errors.hasErrors() || (tempUser = userService.findByEmail(form.getEmail())).isEmpty()) {
            return loginUser(form);
        }

        final Optional<String> tempPass = userService.getPasswordHash(tempUser.get());

        if (tempPass.isEmpty() || !tempPass.get().equals(form.getPassword())) {
            return loginUser(form);
        }

        return new ModelAndView("redirect:/");
    }
}
