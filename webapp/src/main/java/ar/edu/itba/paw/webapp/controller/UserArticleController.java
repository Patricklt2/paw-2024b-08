package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.form.CreateArticleForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


@Controller
public class UserArticleController {

    private final UserArticleService userArticleService;
    private final UserService userService;
    private final TagService tagService;
    private final CommunityService communityService;
    private final int PAGE_SIZE = 15;

    public UserArticleController(UserArticleService userArticleService, UserService userService, TagService tagService, CommunityService communityService) {
        this.userArticleService = userArticleService;
        this.userService = userService;
        this.tagService = tagService;
        this.communityService = communityService;
    }

    @ModelAttribute("tagList")
    public List<Tag> tagList() {
        return tagService.getAll();
    }

    @RequestMapping(path="/community/{community}/articles/create", method = RequestMethod.GET)
    public ModelAndView createArticle(@PathVariable("community") String community,
                                      @ModelAttribute("createArticle") CreateArticleForm form,
                                      BindingResult errors) {
        if (userService.getCurrentUser() == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("createArticle");

        mav.addObject("tagList", tagList());
        mav.addObject("community", community);
        return mav;
    }

    @RequestMapping(path = "/community/{community}/articles/create" , method = RequestMethod.POST)
    public ModelAndView createArticlePost(@PathVariable String community,
                                         @Valid @ModelAttribute("createArticle") CreateArticleForm form,
                                         BindingResult errors) {

        if (errors.hasErrors()) {
            return createArticle(community, form, errors);
        }

        if (form.getTags() == null) {
            form.setTags(Collections.emptyList());
        }

        User user = userService.getCurrentUser();
        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        final UserArticle t = userArticleService.create(user, form.getTitle(), form.getBody(), form.getTags(),
                form.getAttachmentsBytes(), community);

        return new ModelAndView("redirect:/articles/" + t.getId());
    }

    @RequestMapping(path = "/community/{community}/articles/{articleId:\\d+}", method = RequestMethod.GET)
    public ModelAndView articleView(@PathVariable String community, @PathVariable long articleId) {
        Community com = communityService.findByName(community);

        if (com == null) {
            return new ModelAndView("redirect:/");
        }

        UserArticle article = userArticleService.find(articleId);
        if (article == null) {
            return new ModelAndView("redirect:/{community}");
        }

        ModelAndView mav = new ModelAndView("userArticle");

        mav.addObject("article", article);

        boolean ownsArticle = article.getUser() == userService.getCurrentUser();
        mav.addObject("ownsArticle", ownsArticle);

        mav.addObject("community", com);

        return mav;
    }

    @RequestMapping(path = "/community/{community}/articles", method = RequestMethod.GET)
    public ModelAndView articles(@PathVariable String community,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "newest") String order) {
        Community com = communityService.findByName(community);

        if (com == null) {
            return new ModelAndView("redirect:/");
        }

        Map<String, Function<Integer, Pagination<UserArticle>>> orderBy = Map.of(
                "newest", (p) -> userArticleService.getByCommunityPaginatedCreatedAtDesc(com, 15, PAGE_SIZE),
                "oldest", (p) -> userArticleService.getByCommunityPaginatedCreatedAtAsc(com, 15, PAGE_SIZE)
                );

        Pagination<UserArticle> pagination = orderBy.getOrDefault(order, orderBy.get("newest")).apply(page);

        ModelAndView mav = new ModelAndView("communityArticles");

        mav.addObject("pagination", pagination);
        mav.addObject("articles", pagination.getContent());
        mav.addObject("community", com);

        return mav;
    }


}
