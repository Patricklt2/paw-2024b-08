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
public class UserProfileControler {
    private final UserThreadService uTS;
    private final UserAnswerService uAS;
    private final UserService uS;

    @Autowired
    public UserProfileControler(UserThreadService userThreadService, UserAnswerService userAnswerService, UserService userService) {
        this.uTS = userThreadService;
        this.uAS = userAnswerService;
        this.uS = userService;
    }

    @RequestMapping(path = "/user/profile", method = RequestMethod.GET)
    public ModelAndView showUserProfile() {
        ModelAndView mav = new ModelAndView("userProfile");
        return mav;
    }

}
