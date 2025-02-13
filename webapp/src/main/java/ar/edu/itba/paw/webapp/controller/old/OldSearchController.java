package ar.edu.itba.paw.webapp.controller.old;

import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class OldSearchController {

    private final UserThreadService userThreadService;

    @Autowired
    public OldSearchController(UserThreadService userThreadService) {
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path = "/search", method = RequestMethod.GET)
    public ModelAndView threadView(@RequestParam(required = false) String query) {
        if (query == null || query.isEmpty()) {
            return new ModelAndView("redirect:/");
        }

        ModelAndView mav = new ModelAndView("search");
        List<UserThread> threads = userThreadService.searchByText(query, false);
        mav.addObject("threads", threads);
        return mav;
    }
}
