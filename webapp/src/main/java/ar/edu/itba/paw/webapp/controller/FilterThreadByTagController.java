package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserThreadService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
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

    @RequestMapping(path = "/tags", method = RequestMethod.GET)
    public ModelAndView tagFilterView(@RequestParam(name = "t", required = false) List<String> query,
            @RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("tagsearch");

        if (page <= 0) {
            page = 1;
        }

        // TODO: Not nice
        List<Tag> TAGS = ts.getAllPaginated(1, 100).getContent();

        if (query != null) {
            if (query.size() > TAGS.size()) {
                return new ModelAndView("redirect:/tags");
            }

            List<Tag> filteredTagList = TAGS.stream()
                    .filter(tag -> query.contains(tag.getTag())).toList();
            Pagination<UserThread> pagination = uts.findByTagsPaginated(filteredTagList, page, 15);

            if (page != 1 && pagination.getContent().isEmpty()) {
                pagination = uts.findByTagsPaginated(filteredTagList, 1, 15);
            }

            mav.addObject("query", filteredTagList.stream().map(Tag::getTag).toList());
            mav.addObject("threads", pagination.getContent());
            mav.addObject("pagination", pagination);
        }

        mav.addObject("tags", TAGS);

        return mav;
    }
}
