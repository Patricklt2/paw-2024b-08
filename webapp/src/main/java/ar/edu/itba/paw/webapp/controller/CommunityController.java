package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.form.CreateCommunityForm;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/community")
public class CommunityController {
    private final CommunityService communityService;
    private final UserService userService;
    private final TagService tagService;
    private final UserThreadService threadService;

    @Autowired
    public CommunityController(CommunityService communityService, UserService userService, TagService tagService,
            UserThreadService threadService) {
        this.communityService = communityService;
        this.userService = userService;
        this.tagService = tagService;
        this.threadService = threadService;
    }

    @RequestMapping(path = { "", "/" }, method = RequestMethod.GET)
    public ModelAndView allCommunities(@RequestParam(defaultValue = "1") Integer page) {
        final ModelAndView mav = new ModelAndView("communityTab");

        User user = userService.getCurrentUser();

        Pagination<Community> communityList = communityService.getAllCommunitiesPaginated(page, 15);

        mav.addObject("communities", communityList);
        mav.addObject("user", user);
        mav.addObject("hasUserRole", user != null && user.isUser());
        return mav;
    }

    @RequestMapping(path = "/create", method = RequestMethod.GET)
    public ModelAndView createCommunity(@ModelAttribute("createCommunity") CreateCommunityForm form,
            BindingResult errors) {
        if (userService.getCurrentUser() == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("createCommunity");

        mav.addObject("tagList", tagService.getAll());
        return mav;
    }

    @RequestMapping(path = "/create", method = RequestMethod.POST)
    public ModelAndView createCommunityPost(@ModelAttribute("createCommunty") CreateCommunityForm form,
            BindingResult errors) {
        if (errors.hasErrors()) {
            return createCommunity(form, errors);
        }

        User user = userService.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        Community community = communityService.create(user, form.getName(),
                form.getAttachmentsBytes().isEmpty() ? null : form.getAttachmentsBytes().getFirst(), form.getTags(),
                form.getDescription());

        return new ModelAndView("redirect:/community/" + community.getCommunity());
    }

    @RequestMapping(path = "/{name}", method = RequestMethod.GET)
    public ModelAndView community(@PathVariable String name,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "newest") String order) {
        final ModelAndView mav = new ModelAndView("community");

        if (page <= 0) {
            page = 1;
        }

        Community community = communityService.findByName(name);

        Map<String, Function<Integer, Pagination<UserThread>>> orderBy = Map.of(
                "newest", (p) -> threadService.getByCommunityPaginatedCreatedAtDesc(p, 15, community),
                "oldest", (p) -> threadService.getByCommunityPaginatedCreatedAtAsc(p, 15, community),
                "most_answers", (p) -> threadService.getByCommunityPaginatedAnswerCountDesc(p, 15, community),
                "least_answers", (p) -> threadService.getByCommunityPaginatedAnswerCountAsc(p, 15, community));

        Pagination<UserThread> pagination = orderBy.getOrDefault(order, orderBy.get("newest")).apply(page);
        Pagination<User> communityUsers = userService.getAllUsersByCommunityPaginated(1,100, community);

        User user = userService.getCurrentUser();
        // TODO: Remove once communities have a landing page

        mav.addObject("communityUsers", communityUsers.getContent());
        mav.addObject("hasUserRole", user != null && user.isUser());
        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);
        mav.addObject("community", community);
        mav.addObject("user", user);

        return mav;
    }

    @RequestMapping(path = "/{name}/create", method = RequestMethod.GET)
    public ModelAndView createCommunityThread(@PathVariable String name) {
        final ModelAndView mav = new ModelAndView("redirect:/createThread/" + name);
        return mav;
    }

    @RequestMapping(path = "/{name}/follow", method = RequestMethod.POST)
    public ModelAndView followCommunity(@PathVariable String name) {
        User user = userService.getCurrentUser();

        Community community = communityService.findByName(name);
        if (community == null) {
            return new ModelAndView("redirect:/community");
        }

        userService.followCommunity(user, community);

        return new ModelAndView("redirect:/community/" + name);
    }

    @RequestMapping(path = "/{name}/unfollow", method = RequestMethod.POST)
    public ModelAndView unfollowCommunity(@PathVariable String name) {
        User user = userService.getCurrentUser();

        Community community = communityService.findByName(name);
        if (community == null) {
            return new ModelAndView("redirect:/community");
        }

        userService.unfollowCommunity(user, community);

        return new ModelAndView("redirect:/community/" + name);
    }
}
