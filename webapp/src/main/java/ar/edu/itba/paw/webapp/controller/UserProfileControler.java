package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserThread;

@Controller
public class UserProfileControler {
    private final UserThreadService uTS;
    private final UserAnswerService uAS;
    private final UserService uS;

    @Autowired
    public UserProfileControler(UserThreadService userThreadService, UserAnswerService userAnswerService,
            UserService userService) {
        this.uTS = userThreadService;
        this.uAS = userAnswerService;
        this.uS = userService;
    }

    @RequestMapping(path = "/user", method = RequestMethod.GET)
    public ModelAndView getCurrentUserProfile() {
        Optional<User> user = uS.getCurrentUser();

        if (user.isEmpty()) {
            return new ModelAndView("redirect:/login");
        }

        return getUserProfile(user.get().getUsername());
    }

    @RequestMapping(path = "/user/{username}", method = RequestMethod.GET)
    public ModelAndView getUserProfile(@PathVariable String username) {
        User user = uS.findByUsername(username).orElse(null);

        if (user == null) {
            return new ModelAndView("404");
        }
        Optional<User> currentUser = uS.getCurrentUser();

        boolean isCurrentUsersProfile = false;

        if (currentUser.isPresent()) {
            isCurrentUsersProfile = currentUser.get().equals(user);
        }

        ModelAndView mav = new ModelAndView("userProfile");
        mav.addObject("isCurrentUsersProfile", isCurrentUsersProfile);
        mav.addObject("user", user);
        return mav;
    }

    @RequestMapping(path = "/user/{username}/threads", method = RequestMethod.GET)
    public ModelAndView getUserThreads(@PathVariable String username, @RequestParam(defaultValue = "1") Integer page) {
        User user = uS.findByUsername(username).orElse(null);

        if (user == null) {
            return new ModelAndView("404");
        }

        final Pagination<UserThread> pagination = uTS.findByUserPaginatedCreatedAtDesc(user, page, 25);

        ModelAndView mav = new ModelAndView("myThreads");

        mav.addObject("user", user);
        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }
}
