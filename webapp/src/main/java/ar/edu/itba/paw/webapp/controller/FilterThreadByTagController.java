package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserThreadService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class FilterThreadByTagController {
    private final UserThreadService uts;
    private final TagService ts;

    @Autowired
    public FilterThreadByTagController(UserThreadService uts, TagService ts) {
        this.uts = uts;
        this.ts = ts;
    }

    @RequestMapping(path = "/tags/{tagList}", method = RequestMethod.GET)
    public ModelAndView tagFilterView(@PathVariable String tagList) {
        ModelAndView mav = new ModelAndView("tags");

        List<String> tagStrs = List.of(tagList.split("\\+"));
        List<Tag> TAGS = ts.getAll().stream()
                .filter(tag -> tagStrs.contains(tag.getTag())).toList();

        List<UserThread> userThreads = uts.findByTags(TAGS);
        mav.addObject("userThreads", userThreads);

        return mav;
    }
}
