package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class SearchController {

    private final UserThreadService userThreadService;

    @Autowired
    public SearchController(UserThreadService userThreadService) {
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path = "/search", method = RequestMethod.GET)
    public ModelAndView threadView(@RequestParam("query") String query) {
        if (query == null || query.isEmpty()) {
            return new ModelAndView("redirect:/");
        }
        ModelAndView mav = new ModelAndView("search");
        List<UserThread> threads = userThreadService.searchByText(query, false); //TODO: hardcoded as inclusive for now
        mav.addObject("threads", threads);
        return mav;
    }
}
