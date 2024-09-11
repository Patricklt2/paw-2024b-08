package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.UserWithoutRoles;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
public class ErrorController {
    private final UserThreadService uTS;
    private final UserAnswerService uAS;

    @Autowired
    public ErrorController(UserThreadService userThreadService, UserAnswerService userAnswerService, UserService userService) {
        this.uTS = userThreadService;
        this.uAS = userAnswerService;
    }

    @RequestMapping(path = "/error404", method = RequestMethod.GET)
    public ModelAndView showError404() {
        ModelAndView mav = new ModelAndView("error404");
        return mav;
    }
    @RequestMapping(path = "/error403", method = RequestMethod.GET)
    public ModelAndView showError403() {
        ModelAndView mav = new ModelAndView("error403");
        return mav;
    }
}