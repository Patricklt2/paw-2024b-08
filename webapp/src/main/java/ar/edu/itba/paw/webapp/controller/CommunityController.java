package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.form.CreateCommunityForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CommunityController {

    private final CommunityService communityService;
    private final UserService userService;
    private final TagService tagService;

    @Autowired
    public CommunityController(CommunityService communityService, UserService userService, TagService tagService) {
        this.communityService = communityService;
        this.userService = userService;
        this.tagService = tagService;
    }

    @RequestMapping(path="/community/create", method = RequestMethod.GET)
    public ModelAndView createCommunity(@ModelAttribute("createCommunity") CreateCommunityForm form, BindingResult errors) {
        if (userService.getCurrentUser() == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("createCommunity");

        mav.addObject("tagList", tagService.getAll());
        return mav;
    }

    @RequestMapping(path="/community/create", method=RequestMethod.POST)
    public ModelAndView createCommunityPost(@ModelAttribute("createCommunty") CreateCommunityForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return createCommunity(form, errors);
        }

        User user = userService.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        communityService.create(user, form.getName(), form.getAttachmentsBytes().getFirst(), form.getTags(), form.getDescription());
        return new ModelAndView("redirect:/admin/");
    }


}
