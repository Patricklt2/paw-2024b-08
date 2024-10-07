package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.form.AnswerForm;
import ar.edu.itba.paw.webapp.form.ReportForm;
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
public class UserAnswerController {

    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;
    private final UserService userService;
    private final int PAGE_SIZE = 20;

    @Autowired
    public UserAnswerController(UserAnswerService userAnswerService, UserThreadService userThreadService, UserService userService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
    }

    @RequestMapping(path = "thread/{threadId}/answer/{answerId}", method = RequestMethod.GET)
    public ModelAndView answerDetail(@PathVariable Long answerId,
                                     @PathVariable Long threadId,
                                     @RequestParam(defaultValue = "1") Integer page,
                                     @ModelAttribute("reportForm") ReportForm reportForm,
                                     BindingResult reportErrors,
                                     @Valid @ModelAttribute("postAnswer") AnswerForm answerForm,
                                     BindingResult answerErrors) {
        if (page <= 0) {
            page = 1;
        }

        ModelAndView mav = new ModelAndView("userAnswer");

        Optional<UserAnswer> originalAnswer = userAnswerService.findById(answerId);
        if (originalAnswer.isEmpty()) {
            return new ModelAndView("redirect:/thread/{threadId}");
        }

        Pagination<UserAnswer> answerAnswers = userAnswerService.findByAnswerPaginated(originalAnswer.get(), page, PAGE_SIZE);

        long tid = originalAnswer.get().getThreadId();

        if (tid != threadId) {
            return new ModelAndView("redirect:/thread/{threadId}");
        }

        Optional<UserThread> thread = userThreadService.findById(tid);

        if (thread.isEmpty()) {
            return new ModelAndView("redirect:/thread/{threadId}");
        }

        Optional<User> user = userService.getCurrentUser();

        List<Long> upvotedAnswers;

        boolean ownsThread;

        if (user.isPresent()) {
            upvotedAnswers = userAnswerService.getUpvotedAnswersIds(user.get(), thread.get());
            ownsThread = user.get().getUsername().equals(thread.get().getOwner()) || user.get().isAdmin() || user.get().isRootAdmin();
        } else {
            upvotedAnswers = Collections.emptyList();
            ownsThread = false;
        }

        mav.addObject("thread", thread.get());
        mav.addObject("originalAnswer", originalAnswer.get());
        mav.addObject("answerAnswers", answerAnswers.getContent());
        mav.addObject("errors", answerErrors);
        mav.addObject("upvotedAnswers", upvotedAnswers);
        mav.addObject("pagination", answerAnswers);

        return mav;
    }

    @RequestMapping(path = "/thread/{threadId}/answer/{answerId}/postAnswer", method = RequestMethod.POST)
    public ModelAndView answerDetailAnswer(@PathVariable Long answerId,
                                           @PathVariable Long threadId,
                                           @ModelAttribute("reportForm") ReportForm reportForm,
                                           BindingResult reportErrors,
                                           @Valid @ModelAttribute("postAnswer") AnswerForm answerForm,
                                           BindingResult answerErrors, HttpServletRequest request) {
        if (answerErrors.hasErrors()) {
            ModelAndView mav = answerDetail(answerId, threadId, 1, reportForm, reportErrors, answerForm, answerErrors);
            mav.addObject("showModal", true);
            return mav;
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user == null) {
            ModelAndView mav = new ModelAndView("redirect:/login");
            mav.addObject("error", "You must be logged in to post an answer.");
            return mav;
        }

        Optional<UserAnswer> answer = userAnswerService.findById(answerId);

        if (answer.isEmpty() || answer.get().getLevel() != 0) {
            return new ModelAndView("redirect:/");
        }

        long tid = answer.get().getThreadId();

        if (tid != threadId) {
            return new ModelAndView("redirect:/");
        }

        UserThread thread = userThreadService.findById(tid).orElse(null);
        if (thread == null) {
            ModelAndView mav = new ModelAndView("redirect:/");
            mav.addObject("error", "Thread not found.");
            return mav;
        }

        if (thread.getIsClosed()) {
            ModelAndView mav = new ModelAndView("redirect:/success");
            mav.addObject("error", "This thread is already closed.");
            return mav;
        }

        userAnswerService.create(user, answer.get(), answerForm.getBody(), answerForm.getAttachmentsBytes());

        answerForm.setBody("");

        return new ModelAndView("redirect:/success");
    }
}
