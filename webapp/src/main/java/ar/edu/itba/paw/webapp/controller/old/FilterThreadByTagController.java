package ar.edu.itba.paw.webapp.controller.old;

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
import java.util.Map;
import java.util.function.Function;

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
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "trending") String order) {
        ModelAndView mav = new ModelAndView("tagsearch");

        if (page <= 0) {
            page = 1;
        }

        List<Tag> TAGS = ts.getAll();

        if (query != null) {
            if (query.size() > TAGS.size()) {
                return new ModelAndView("redirect:/tags");
            }

            List<Tag> filteredTagList = TAGS.stream()
                    .filter(tag -> query.contains(tag.getTag())).toList();

            Map<String, Function<Integer, Pagination<UserThread>>> orderBy = Map.of(
                    "trending", (p) -> uts.findByTagsPaginatedTrending(filteredTagList, p, 15),
                    "newest", (p) -> uts.findByTagsPaginatedCreatedAtDesc(filteredTagList, p, 15),
                    "oldest", (p) -> uts.findByTagsPaginatedCreatedAtAsc(filteredTagList, p, 15),
                    "most_answers", (p) -> uts.findByTagsPaginatedAnswerCountDesc(filteredTagList, p, 15),
                    "least_answers", (p) -> uts.findByTagsPaginatedAnswerCountAsc(filteredTagList, p, 15));

            Pagination<UserThread> pagination = orderBy.getOrDefault(order, orderBy.get("trending")).apply(page);

            mav.addObject("order", order);
            mav.addObject("query", filteredTagList.stream().map(Tag::getTag).toList());
            mav.addObject("threads", pagination.getContent());
            mav.addObject("pagination", pagination);
        }

        mav.addObject("tags", TAGS);
        mav.addObject("trendingTags", ts.getTrending());

        return mav;
    }
}
