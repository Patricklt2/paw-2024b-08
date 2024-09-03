package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(path="/register", method = RequestMethod.GET)
    public ModelAndView registerUser(@ModelAttribute("register") RegisterForm form) {
        final ModelAndView mav = new ModelAndView("register");
        return mav;
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView registerUserPost(@ModelAttribute("register") RegisterForm form, BindingResult errors) {
        if( errors.hasErrors() || userService.findByEmail(form.getEmail()).isPresent() || !form.getPassword().equals(form.getPasswordConfirmation())) {
            return registerUser(form); //TODO agregar mensaje de error (y hacer que funcione)
        }

        userService.create(form.getEmail(), form.getPassword());

        //TODO login user

        return new ModelAndView("redirect:/");
    }
}
