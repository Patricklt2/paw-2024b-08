package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.services.EmailService;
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
import java.util.Map;

@Controller
public class PostAnswerController {

    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;
    private final EmailService emailService;

    public PostAnswerController(UserAnswerService userAnswerService, UserThreadService userThreadService, EmailService emailService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.emailService = emailService;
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
        return new ModelAndView("postanswer");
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

        try {
            userAnswerService.create(user, thread, form.getBody(), Collections.emptyList());//TODO handle attachments
        } catch(UserAlreadyRepliedException e) {
            return new ModelAndView("redirect:/");//TODO handle error message
        }

        //If all services worked as intended then a notification email will be sent
        try {
            final String templateName = "responseEmailTemplate";
            emailService.sendSimpleMessageTemplate(thread.getUser().getEmail(),"A thread you own has been replied to!"
                    ,Map.of("thread_name",thread.getTitle(),"answer_body",form.getBody(),"url",getThreadUrl(threadId))
                    ,templateName);
        } catch (IllegalArgumentException e) {
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("redirect:/");
    }

    private String getThreadUrl(final long threadId) {
        //Use in local testing
       // return "http://localhost:8080/webapp_war/thread/" + threadId;

        return "http://pawserver.it.itba.edu.ar/paw-2024b-08/thread/" + threadId;
    }
}
