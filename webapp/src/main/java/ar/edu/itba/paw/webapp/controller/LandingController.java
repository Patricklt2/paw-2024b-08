package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
public class LandingController {

    private final UserService us;
    private final UserThreadService ut;
    private final UserAnswerService ua;

    @ModelAttribute("userthread")
    public Optional<UserThread[]> userthread() {
        UserThread[] threads = new UserThread[2];

        threads[0] = ut.findById(1).get();
        threads[1] = ut.findById(2).get();

        return Optional.of(threads);
    }

    @Autowired
    public LandingController(final UserService us, final ImageService is, final TagService ts,
                             final UserThreadService ut, final UserAnswerService ua) {
        this.us = us;
        this.ut = ut;
        this.ua=ua;
    }

    public LandingController(UserService us, UserThreadService ut, UserAnswerService ua) {
        this.us = us;
        this.ut = ut;
        this.ua = ua;
    }

    @RequestMapping(path = "/landing", method = RequestMethod.GET)
    public ModelAndView landing() {

        final ModelAndView mav = new ModelAndView("landing");
        userthread().ifPresent(thread -> mav.addObject("userthread", thread));
        return mav;
    }
}
