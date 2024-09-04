package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;
import ar.edu.itba.paw.webapp.form.AnswerForm;
import ar.edu.itba.paw.webapp.form.CreateThreadForm;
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

    private UserAnswerService userAnswerService;
    private UserThreadService userThreadService;

    private User loggedUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();

        if (session != null && session.getPrincipal() instanceof WebUserDetails details) {
            details.getUser();
        }
        return null;
    }


    @RequestMapping(path="/thread/{threadId}/postAnswer", method = RequestMethod.GET)
    public ModelAndView openThread(@ModelAttribute("postAnswer") AnswerForm form) {
        final ModelAndView mav = new ModelAndView("addanswer");
        return mav;
    }

    @RequestMapping(path = "/thread/{threadId}/postAnswer", method = RequestMethod.POST)
    public ModelAndView createThreadPost(@PathVariable("threadId") Long threadId, @ModelAttribute("postAnswer") AnswerForm form) {

        User user = loggedUser();
        if (user == null) {
            return new ModelAndView("redirect:/register"); //TODO agregar mensaje de error
        }
        UserThread thread = userThreadService.findById(threadId).isPresent() ?
                userThreadService.findById(threadId).get() : null;

        if (thread == null) {
            return new ModelAndView("redirect:/"); //TODO agregar mensaje de error
        }

        userAnswerService.create(user, thread, form.getBody(), form.getAttachments());

        return new ModelAndView("redirect:/");
    }

}
