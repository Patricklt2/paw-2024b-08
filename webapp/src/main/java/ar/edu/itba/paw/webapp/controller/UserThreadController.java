package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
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
import java.util.Optional;

@Controller
public class UserThreadController {
    private final UserThreadService userThreadService;
    private final UserAnswerService userAnswerService;
    private final UserService userService;

    @Autowired
    public UserThreadController(UserAnswerService userAnswerService, UserThreadService userThreadService, UserService userService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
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
            ModelAndView mav = new ModelAndView("redirect:/thread/{id}");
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
}
