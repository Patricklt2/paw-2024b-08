package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LandingController {
    private final UserService us;
    private final TagService ts;
    private final UserThreadService uts;
    private final UserAnswerService uas;

    @Autowired
    public LandingController(final UserService us, final TagService ts,
            final UserThreadService uts, final UserAnswerService uas) {
        this.us = us;
        this.ts = ts;
        this.uts = uts;
        this.uas = uas;
    }

    public List<UserThread> userthread(final int page) {
        // Harcoded until properly implemented
        return uts.get(page, 15);
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView landing(@RequestParam(defaultValue = "1") Integer page) {
        final ModelAndView mav = new ModelAndView("landing");
        mav.addObject("userthread", userthread(page));
        return mav;
    }
}
