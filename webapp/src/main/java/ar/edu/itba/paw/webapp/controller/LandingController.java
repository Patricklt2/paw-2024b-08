package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.services.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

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

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView landing(@RequestParam(defaultValue = "1") Integer page) {
        final ModelAndView mav = new ModelAndView("landing");

        if (page <= 0) {
            page = 1;
        }

        Pagination<UserThread> pagination = uts.getPaginated(page, 15);

        if (page != 1 && pagination.getContent().isEmpty()) {
            pagination = uts.getPaginated(1, 15);
        }

        Optional<User> user = us.getCurrentUser();

        boolean hasUserRole = false;

        if (user.isPresent()) {
            List<Roles> roles = user.get().getRoles();
            if (roles.contains(Roles.USER)) {
                hasUserRole = true;
            }
        }

        mav.addObject("hasUserRole", hasUserRole);
        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/success", method = RequestMethod.GET)
    public ModelAndView success() {
        return new ModelAndView("success");
    }
}
