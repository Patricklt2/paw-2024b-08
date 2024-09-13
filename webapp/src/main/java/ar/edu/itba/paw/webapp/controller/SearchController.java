package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.SearchHit;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.form.AnswerForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class SearchController {

    private final UserThreadService userThreadService;

    @Autowired
    public SearchController(UserThreadService userThreadService) {
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path = "/search?query={query}", method = RequestMethod.GET)
    public ModelAndView threadView(@PathVariable String query) {
        if (query == null || query.isEmpty()) {
            return new ModelAndView("redirect:/");
        }
        ModelAndView mav = new ModelAndView("search");
        List<SearchHit> threads = userThreadService.searchByText(query, false); //TODO: hardcoded as inclusive for now
        mav.addObject("threads", threads);
        return mav;
    }
}
