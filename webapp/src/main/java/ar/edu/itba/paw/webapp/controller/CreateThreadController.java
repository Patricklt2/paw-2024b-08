package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.form.CreateThreadForm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collections;
import java.util.List;

import javax.validation.Valid;

import ar.edu.itba.paw.models.UserThread;

@Controller
public class CreateThreadController {
    private final TagService tagService;
    private final UserService userService;
    private final UserThreadService userThreadService;

    @Autowired
    public CreateThreadController(final TagService tagService, UserService userService,
            final UserThreadService userThreadService) {
        this.tagService = tagService;
        this.userService = userService;
        this.userThreadService = userThreadService;
    }

    @ModelAttribute("tagList")
    public List<Tag> tagList() {
        return tagService.getAll();
    }

    @RequestMapping(path = { "/createThread", "/createThread/{community}" }, method = RequestMethod.GET)
    public ModelAndView openThread(@PathVariable(required = false) String community,
            @ModelAttribute("createThread") CreateThreadForm form,
            BindingResult errors) {
        if (userService.getCurrentUser() == null) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("createThread");

        mav.addObject("tagList", tagList());
        return mav;
    }

    @RequestMapping(path = { "/createThread", "/createThread/{community}" }, method = RequestMethod.POST)
    public ModelAndView createThreadPost(@PathVariable(required = false) String community,
            @Valid @ModelAttribute("createThread") CreateThreadForm form,
            BindingResult errors) {

        if (errors.hasErrors()) {
            return openThread(community, form, errors);
        }

        if (form.getTags() == null) {
            form.setTags(Collections.emptyList());
        }

        User user = userService.getCurrentUser();
        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        final UserThread t = userThreadService.create(user, form.getTitle(), form.getBody(), form.getTags(),
                form.getAttachmentsBytes(), community);

        return new ModelAndView("redirect:/thread/" + t.getId());
    }
}
