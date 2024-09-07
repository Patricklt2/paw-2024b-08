package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;
import ar.edu.itba.paw.webapp.form.AnswerForm;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collections;

@Controller
public class PostAnswerController {

    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;

    public PostAnswerController(UserAnswerService userAnswerService, UserThreadService userThreadService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
    }

    private User loggedUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();

        if (session != null && session.getPrincipal() instanceof WebUserDetails details) {
            return details.getUser();
        }
        return null;
    }


    @RequestMapping(path="/thread/{threadId}/postAnswer", method = RequestMethod.GET)
    public ModelAndView openThread(@ModelAttribute("postAnswer") AnswerForm form) {
        final ModelAndView mav = new ModelAndView("postanswer");
        return mav;
    }

    @RequestMapping(path = "/thread/{threadId}/postAnswer", method = RequestMethod.POST)
    public ModelAndView createThreadPost(@PathVariable("threadId") Long threadId, @ModelAttribute("postAnswer") AnswerForm form) {

        User user = loggedUser();
        if (user == null) {
            return new ModelAndView("redirect:/login"); //TODO agregar mensaje de error
        }
        UserThread thread = userThreadService.findById(threadId).isPresent() ?
                userThreadService.findById(threadId).get() : null;

        if (thread == null) {
            return new ModelAndView("redirect:/"); //TODO agregar mensaje de error
        }

        try {
            userAnswerService.create(user, thread, form.getBody(), Collections.emptyList());//TODO handle attachments
        } catch(UserAlreadyRepliedException e) {
            return new ModelAndView("redirect:/thread/{threadId}");//TODO handle error message
        }

        return new ModelAndView("redirect:/thread/{threadId}");
    }

}
