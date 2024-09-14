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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collections;
import java.util.List;

import javax.validation.Valid;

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
        // TODO: Not nice
        return tagService.getAllPaginated(1, 100).getContent();
    }

    @RequestMapping(path = "/createThread", method = RequestMethod.GET)
    public ModelAndView openThread(@ModelAttribute("createThread") CreateThreadForm form, BindingResult errors) {
        if (userService.getCurrentUser().isEmpty()) {
            return new ModelAndView("redirect:/login");
        }

        final ModelAndView mav = new ModelAndView("createThread");

        mav.addObject("tagList", tagList());
        return mav;
    }

    @RequestMapping(path = "/createThread", method = RequestMethod.POST)
    public ModelAndView createThreadPost(@Valid @ModelAttribute("createThread") CreateThreadForm form,
            BindingResult errors) {

        if (errors.hasErrors()) {
            return openThread(form, errors); // TODO agregar mensaje de error
        }

        if (form.getTags() == null) {
            form.setTags(Collections.emptyList());
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user == null) {
            return new ModelAndView("redirect:/login"); // TODO agregar mensaje de error
        }

        userThreadService.create(user, form.getTitle(), form.getBody(), form.getTags(), Collections.emptyList());

        return new ModelAndView("redirect:/");
    }
}
