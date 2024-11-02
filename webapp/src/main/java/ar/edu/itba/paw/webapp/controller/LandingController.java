package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Tag;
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
import java.util.Map;
import java.util.function.Function;

@Controller
public class LandingController {
    private final UserService us;
    private final UserThreadService uts;
    private final TagService ts;

    @Autowired
    public LandingController(final UserService us, final UserThreadService uts, final TagService ts) {
        this.us = us;
        this.uts = uts;
        this.ts = ts;
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView landing(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "newest") String order) {
        final ModelAndView mav = new ModelAndView("landing");

        if (page <= 0) {
            page = 1;
        }

        Map<String, Function<Integer, Pagination<UserThread>>> orderBy = Map.of(
                "newest", (p) -> uts.getPaginatedCreatedAtDesc(p, 15),
                "oldest", (p) -> uts.getPaginatedCreatedAtAsc(p, 15),
                "most_answers", (p) -> uts.getPaginatedAnswerCountDesc(p, 15),
                "least_answers", (p) -> uts.getPaginatedAnswerCountAsc(p, 15));

        Pagination<UserThread> pagination = orderBy.getOrDefault(order, orderBy.get("newest")).apply(page);

        User user = us.getCurrentUser();
        List<User> podium = us.getPodium();
        List<Tag> trendingTags = ts.getTrending();

        mav.addObject("hasUserRole", user != null && user.isUser());
        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);
        mav.addObject("podium", podium);
        mav.addObject("trendingTags", trendingTags);

        return mav;
    }

    /**
     * @deprecated Unused
     */
    @Deprecated(forRemoval = true)
    @RequestMapping(path = "/myThreads", method = RequestMethod.GET)
    public ModelAndView myThreads(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "newest") String order) {
        if (page <= 0) {
            page = 1;
        }

        User user = us.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/");
        }

        final ModelAndView mav = new ModelAndView("myThreads");

        Map<String, Function<Integer, Pagination<UserThread>>> orderBy = Map.of(
                "newest", (p) -> uts.getPaginatedCreatedAtDesc(p, 15),
                "oldest", (p) -> uts.getPaginatedCreatedAtAsc(p, 15),
                "most_answers", (p) -> uts.getPaginatedAnswerCountDesc(p, 15),
                "least_answers", (p) -> uts.getPaginatedAnswerCountAsc(p, 15));

        Pagination<UserThread> pagination = orderBy.getOrDefault(order, orderBy.get("newest")).apply(page);

        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/success", method = RequestMethod.GET)
    public ModelAndView success() {
        return new ModelAndView("success");
    }

    @RequestMapping(path = "/banned", method = RequestMethod.GET)
    public ModelAndView banned() {
        return new ModelAndView("merci");
    }
}
