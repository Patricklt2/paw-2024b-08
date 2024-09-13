package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.services.EmailService;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;

import ar.edu.itba.paw.webapp.form.AnswerForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class UserThreadController {
    private final UserThreadService userThreadService;
    private final UserAnswerService userAnswerService;
    private final UserService userService;

    private final EmailService emailService;

    @Autowired
    public UserThreadController(UserAnswerService userAnswerService, UserThreadService userThreadService,
            UserService userService, EmailService emailService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
        this.emailService = emailService;
    }

    @RequestMapping(path = "/thread/{id:\\d+}/postAnswer", method = RequestMethod.POST)
    public ModelAndView createAnswerPost(@PathVariable Long id,
            @Valid @ModelAttribute("postAnswer") AnswerForm form,
            BindingResult errors, HttpServletRequest request) {
        if (errors.hasErrors()) {
            ModelAndView mav = threadView(id, form, errors);
            mav.addObject("showModal", true);
            return mav;
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user == null) {
            ModelAndView mav = new ModelAndView("redirect:/login");
            mav.addObject("error", "You must be logged in to post an answer.");
            return mav;
        }

        UserThread thread = userThreadService.findById(id).orElse(null);
        if (thread == null) {
            ModelAndView mav = new ModelAndView("redirect:/");
            mav.addObject("error", "Thread not found.");
            return mav;
        }

        try {
            userAnswerService.create(user, thread, form.getBody(), Collections.emptyList());
        } catch (UserAlreadyRepliedException e) {
            return new ModelAndView("redirect:/thread/{id}");
        }

        // If all services worked as intended then a notification email will be sent
        try {
            final String templateName = "responseEmailTemplate";
            emailService.sendSimpleMessageTemplate(thread.getUser().getEmail(), "A thread you own has been replied to!",
                    Map.of("thread_name", thread.getTitle(), "answer_body", form.getBody(), "url", getThreadUrl(id)),
                    templateName);
        } catch (IllegalArgumentException e) {
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("redirect:/thread/{id}");
    }

    @RequestMapping(path = "/thread/{threadId}", method = RequestMethod.GET)
    public ModelAndView threadView(@PathVariable long threadId,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {
        ModelAndView mav = new ModelAndView("userThread");
        UserThread thread = userThreadService.findById(threadId).orElse(null);

        if (thread == null) {
            return new ModelAndView("redirect:/");
        }

        List<UserAnswer> answerList = userAnswerService.findByThread(thread);

        mav.addObject("thread", thread);
        mav.addObject("answers", answerList);

        // TODO: Replace with hasReplied from UserAnswerService when pagination is added
        userService.getCurrentUser().ifPresentOrElse((user) -> {
            boolean replied = answerList.stream().anyMatch(answer -> answer.getUser().equals(user));
            mav.addObject("user_replied", replied);
        }, () -> {
            mav.addObject("user_replied", false);
        });

        mav.addObject("errors", errors);
        mav.addObject("showModal", false);
        return mav;
    }

    @RequestMapping(path = "/thread/{threadId}", method = RequestMethod.POST)
    public ModelAndView threadViewPost(@PathVariable long threadId,
            @RequestParam("selectedAnswer") long selectedAnswer,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {

        Optional<UserThread> thread = userThreadService.findById(threadId);
        Optional<UserAnswer> answer = userAnswerService.findById(selectedAnswer);

        if (answer.isPresent() && thread.isPresent()) {
            userThreadService.markCorrect(thread.get(), answer.get());
        }

        return threadView(threadId, answerForm, errors);
    }

    private String getThreadUrl(final long threadId) {
        // Use in local testing
        // return "http://localhost:8080/webapp_war/thread/" + threadId;

        return "http://pawserver.it.itba.edu.ar/paw-2024b-08/thread/" + threadId;
    }
}
