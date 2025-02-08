package ar.edu.itba.paw.webapp.controller.old;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.services.*;
import ar.edu.itba.paw.webapp.form.CreateArticleForm;
import ar.edu.itba.paw.webapp.form.ReportForm;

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
    private final UserReportsService userReportsService;
    private final int PAGE_SIZE = 15;

    public UserArticleController(UserArticleService userArticleService, UserService userService, TagService tagService,
            CommunityService communityService, UserReportsService userReportsService) {
        this.userArticleService = userArticleService;
        this.userService = userService;
        this.tagService = tagService;
        this.communityService = communityService;
        this.userReportsService = userReportsService;
    }

    @ModelAttribute("tagList")
    public List<Tag> tagList() {
        return tagService.getAll();
    }

    @RequestMapping(path = "/community/{community}/articles/create", method = RequestMethod.GET)
    public ModelAndView createArticle(@PathVariable("community") String community,
            @ModelAttribute("createArticle") CreateArticleForm form,
            BindingResult errors) {
        final ModelAndView mav = new ModelAndView("createArticle");
        mav.addObject("tagList", tagList());
        mav.addObject("community", community);
        return mav;
    }

    @RequestMapping(path = "/community/{community}/articles/create", method = RequestMethod.POST)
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

        final UserArticle t = userArticleService.create(user, form.getTitle(), form.getBody(), form.getTags(),
                form.getAttachmentsBytes(), community);

        return new ModelAndView("redirect:/community/{community}/articles/" + t.getId());
    }

    @RequestMapping(path = "/community/{community}/articles/{articleId:\\d+}", method = RequestMethod.GET)
    public ModelAndView articleView(@PathVariable String community, @PathVariable long articleId,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors) {
        Community com = communityService.findByName(community);

        UserArticle article = userArticleService.find(articleId);

        ModelAndView mav = new ModelAndView("userArticle");

        mav.addObject("article", article);

        String articleLocation = "articleView";

        boolean ownsArticle = article.getUser() == userService.getCurrentUser();
        mav.addObject("ownsArticle", ownsArticle);
        mav.addObject("community", com);
        mav.addObject("articleLocation", articleLocation);

        return mav;
    }

    @RequestMapping(path = "/community/{community}/articles", method = RequestMethod.GET)
    public ModelAndView articles(@PathVariable String community,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "newest") String order) {

        if (page <= 0) {
            page = 1;
        }

        Community com = communityService.findByName(community);

        int p = page;
        Map<String, Function<Integer, Pagination<UserArticle>>> orderBy = Map.of(
                "newest", (a) -> userArticleService.getByCommunityPaginatedCreatedAtDesc(com, p, PAGE_SIZE),
                "oldest", (a) -> userArticleService.getByCommunityPaginatedCreatedAtAsc(com, p, PAGE_SIZE));

        Pagination<UserArticle> pagination = orderBy.getOrDefault(order, orderBy.get("newest")).apply(page);
        Pagination<User> communityUsers = userService.getAllUsersByCommunityPaginated(1, 100, com);
        User user = userService.getCurrentUser();
        boolean following = user != null && communityService.userIsInCommunity(user, com);

        ModelAndView mav = new ModelAndView("communityArticles");

        String articleLocation = "articleList";

        mav.addObject("followsCommunity", following);
        mav.addObject("communityUsers", communityUsers.getContent());
        mav.addObject("hasUserRole", user != null && user.isUser());
        mav.addObject("pagination", pagination);
        mav.addObject("articles", pagination.getContent());
        mav.addObject("community", com);
        mav.addObject("user", user);
        mav.addObject("articleLocation", articleLocation);

        return mav;
    }

    @RequestMapping(path = "/community/{community}/articles/{articleId:\\d+}/report", method = RequestMethod.POST)
    public ModelAndView reportArticle(@PathVariable String community, @PathVariable long articleId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "desc") String order,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors) {
        if (reportErrors.hasErrors()) {
            return articleView(community, articleId, reportForm, reportErrors);
        }

        User user = userService.getCurrentUser();
        UserArticle article = userArticleService.find(articleId);
        userReportsService.report(user, article, reportForm.getReportBody());

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/community/{community}/articles/{articleId:\\d+}/delete", method = RequestMethod.POST)
    public ModelAndView deleteArticle(@PathVariable String community, @PathVariable long articleId) {

        UserArticle article = userArticleService.find(articleId);

        userArticleService.hide(article);

        return new ModelAndView("redirect:/community/{community}");
    }
}
