package ar.edu.itba.paw.webapp.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.form.AnswerForm;

@Controller
public class PostAnswerController {
    private final UserService userService;
    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;

    @Autowired
    public PostAnswerController(final UserService userService,
            final UserAnswerService userAnswerService,
            final UserThreadService userThreadService) {
        this.userService = userService;
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
    }

    // TODO: Remove (replaced with popup)
    @RequestMapping(path = "/thread/{threadId:\\d+}/postAnswer", method = RequestMethod.GET)
    public ModelAndView openThread(@ModelAttribute("postAnswer") AnswerForm form) {
        final ModelAndView mav = new ModelAndView("postanswer");
        return mav;
    }

    @RequestMapping(path = "/thread/{id:\\d+}/postAnswer", method = RequestMethod.POST)
    public ModelAndView createThreadPost(@PathVariable Long id,
            @ModelAttribute("postAnswer") AnswerForm form) {

        User user = userService.getCurrentUser().orElse(null);
        if (user == null) {
            return new ModelAndView("redirect:/login"); // TODO agregar mensaje de error
        }

        UserThread thread = userThreadService.findById(id).orElse(null);
        if (thread == null) {
            return new ModelAndView("redirect:/"); // TODO agregar mensaje de error
        }

        userAnswerService.create(user, thread, form.getBody(), Collections.emptyList()); // TODO handle attachments

        return new ModelAndView("redirect:/thread/{threadId}");
    }
}
