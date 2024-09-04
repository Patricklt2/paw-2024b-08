package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;
import ar.edu.itba.paw.webapp.form.CreateThreadForm;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
public class CreateThreadController {

    private final TagService tagService;
    private final UserService userService;
    private final UserThreadService userThreadService;

    public CreateThreadController(final TagService tagService, UserService userService, final UserThreadService userThreadService) {
        this.tagService = tagService;
        this.userService = userService;
        this.userThreadService = userThreadService;
    }

    private User loggedUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();

        if (session != null && session.getPrincipal() instanceof WebUserDetails details) {
            return details.getUser();
        }
        return null;
    }

    @ModelAttribute("tagList")
    public Optional<List<Tag>> tagList() {
        return Optional.ofNullable(tagService.getAll());
    }

    @RequestMapping(path="/createThread", method = RequestMethod.GET)
    public ModelAndView openThread(@ModelAttribute("createThread") CreateThreadForm form) {
        final ModelAndView mav = new ModelAndView("createthread");
        tagList().ifPresent(tagList -> mav.addObject("tagList", tagList));
        return mav;
    }

    @RequestMapping(path = "/createThread", method = RequestMethod.POST)
    public ModelAndView createThreadPost(@ModelAttribute("createThread") CreateThreadForm form) {
        if (form.getTags() == null) {
            form.setTags(Collections.emptyList());
        }

        User user = loggedUser();
        if (user == null) {
            return new ModelAndView("redirect:/register"); //TODO agregar mensaje de error
        }

        userThreadService.create(user, form.getTitle(), form.getBody(), form.getTags(), Collections.emptyList());

        return new ModelAndView("redirect:/");
    }
}
