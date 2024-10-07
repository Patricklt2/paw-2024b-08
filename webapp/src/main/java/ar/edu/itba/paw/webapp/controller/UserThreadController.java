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

import java.util.*;
import java.util.function.Supplier;

@Controller
public class UserThreadController {
    private final UserThreadService userThreadService;
    private final UserAnswerService userAnswerService;
    private final UserService userService;

    private Pagination<UserAnswer> getThreadAnswers(final String order, final UserThread thread, final int page) {
        final Map<String, Supplier<Pagination<UserAnswer>>> ORDERS = Map.of(
                "newest", () -> userAnswerService.findByThreadPaginatedCreatedAtDesc(thread, page, 20),
                "oldest", () -> userAnswerService.findByThreadPaginatedCreatedAtAsc(thread, page, 20),
                "most_votes", () -> userAnswerService.findByThreadPaginatedVotesDesc(thread, page, 20),
                "least_votes", () -> userAnswerService.findByThreadPaginatedVotesAsc(thread, page, 20));

        return ORDERS.getOrDefault(order, ORDERS.get("newest")).get();
    }

    @Autowired
    public UserThreadController(UserAnswerService userAnswerService, UserThreadService userThreadService,
            UserService userService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/postAnswer", method = RequestMethod.POST)
    public ModelAndView createAnswerPost(@PathVariable Long threadId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "desc") String order,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors,
            @Valid @ModelAttribute("postAnswer") AnswerForm form,
            BindingResult errors, HttpServletRequest request) {
        if (errors.hasErrors()) {
            ModelAndView mav = threadView(threadId, page, order, reportForm, reportErrors, form, errors);
            mav.addObject("showModal", true);
            return mav;
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user == null) {
            ModelAndView mav = new ModelAndView("redirect:/login");
            mav.addObject("error", "You must be logged in to post an answer.");
            return mav;
        }

        UserThread thread = userThreadService.findById(threadId).orElse(null);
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

        try {
            userAnswerService.create(user, thread, form.getBody(), form.getAttachmentsBytes());
        } catch (UserAlreadyRepliedException e) {
            return new ModelAndView("redirect:/success");
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/reportThread", method = RequestMethod.POST)
    public ModelAndView reportThread(@PathVariable Long threadId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "desc") String order,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {
        if (reportErrors.hasErrors()) {
            return threadView(threadId, page, order, reportForm, reportErrors, answerForm, errors);
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user != null) {
            UserThread thread = userThreadService.findById(threadId).orElse(null);
            if (thread != null) {
                userThreadService.reportUserThread(user, thread, reportForm.getReportBody());
            }
        }
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/answer/{answerId:\\d+}/reportAnswer", method = RequestMethod.POST)
    public ModelAndView reportAnswer(@PathVariable Long threadId, @PathVariable Long answerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "desc") String order,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {
        if (reportErrors.hasErrors()) {
            return threadView(threadId, page, order, reportForm, reportErrors, answerForm, errors);
        }

        User user = userService.getCurrentUser().orElse(null);
        if (user != null) {
            UserAnswer answer = userAnswerService.findById(answerId).orElse(null);
            if (answer != null) {
                userAnswerService.reportUserAnswer(user, answer, reportForm.getReportBody());
            }
        }
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}", method = RequestMethod.GET)
    public ModelAndView threadView(@PathVariable long threadId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "newest") String order,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {

        if (page <= 0) {
            page = 1;
        }

        ModelAndView mav = new ModelAndView("userThread");
        UserThread thread = userThreadService.findById(threadId).orElse(null);

        if (thread == null) {
            return new ModelAndView("redirect:/");
        }

        Pagination<UserAnswer> pagination = getThreadAnswers(order, thread, page);

        Optional<User> user = userService.getCurrentUser();

        List<Long> upvotedAnswers;

        boolean ownsThread;

        if (user.isPresent()) {
            upvotedAnswers = userAnswerService.getUpvotedAnswersIds(user.get(), thread);
            ownsThread = user.get().getUsername().equals(thread.getOwner()) || user.get().isAdmin()
                    || user.get().isRootAdmin();
        } else {
            upvotedAnswers = Collections.emptyList();
            ownsThread = false;
        }

        mav.addObject("ownsThread", ownsThread);

        mav.addObject("thread", thread);
        mav.addObject("answers", pagination.getContent());

        mav.addObject("isThreadClosed", thread.getIsClosed());

        mav.addObject("upvotedAnswers", upvotedAnswers);
        mav.addObject("user_replied", user.isPresent() && userAnswerService.hasReplied(thread, user.get()));

        mav.addObject("pagination", pagination);
        mav.addObject("errors", errors);
        mav.addObject("showModal", false);

        return mav;
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/close", method = RequestMethod.POST)
    public ModelAndView threadClose(@PathVariable long threadId) {
        userThreadService.closeThreadById(threadId);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/delete", method = RequestMethod.POST)
    public ModelAndView threadDelete(@PathVariable long threadId) {
        userThreadService.deleteByThreadId(threadId);
        return new ModelAndView("redirect:/?deleted");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/selectAnswer", method = RequestMethod.POST)
    public ModelAndView threadViewPost(@PathVariable long threadId,
            @RequestParam("selectedAnswer") long selectedAnswer,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {

        Optional<UserThread> thread = userThreadService.findById(threadId);
        Optional<UserAnswer> answer = userAnswerService.findById(selectedAnswer);

        if (answer.isPresent() && thread.isPresent() && Objects.equals(answer.get().getThreadId(), thread.get().getId())
                && answer.get().getLevel() == 0) {
            userThreadService.markCorrect(thread.get(), answer.get());
        }

        return new ModelAndView("redirect:/success");
    }

    // GET prevents throwing a 405 error after login (method = {} didn't work)
    @RequestMapping(path = "/thread/{threadId:\\d+}/upvote/{answerId:\\d+}", method = RequestMethod.GET)
    public ModelAndView threadViewUpvote(@PathVariable long threadId, @PathVariable long answerId) {
        return threadViewUpvotePost(threadId, answerId);
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/upvote/{answerId:\\d+}", method = RequestMethod.POST)
    public ModelAndView threadViewUpvotePost(@PathVariable long threadId,
            @PathVariable("answerId") long upvotedAnswer) {
        if (upvotedAnswer == -1) {
            return new ModelAndView("redirect:/success");
        }

        Optional<UserAnswer> answer = userAnswerService.findById(upvotedAnswer);
        Optional<User> user = userService.getCurrentUser();

        if (answer.isPresent() && user.isPresent()) {
            try {
                userAnswerService.upVote(user.get(), answer.get());
            } catch (Exception e) {
                return new ModelAndView("redirect:/success");
            }
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/remove-upvote/{answerId:\\d+}", method = RequestMethod.POST)
    public ModelAndView threadViewRemoveUpvotePost(@PathVariable long threadId,
            @PathVariable("answerId") long upvotedAnswer) {
        if (upvotedAnswer == -1) {
            return new ModelAndView("redirect:/success");
        }

        Optional<UserAnswer> answer = userAnswerService.findById(upvotedAnswer);
        Optional<User> user = userService.getCurrentUser();

        if (answer.isPresent() && user.isPresent()) {
            try {
                userAnswerService.removeVote(user.get(), answer.get());
            } catch (Exception e) {
                return new ModelAndView("redirect:/success");
            }
        }

        return new ModelAndView("redirect:/success");
    }
}
