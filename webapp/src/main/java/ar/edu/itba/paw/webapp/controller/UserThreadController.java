package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserReportsService;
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
    private final UserReportsService userReportsService;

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
            UserService userService, UserReportsService userReportsService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
        this.userReportsService = userReportsService;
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

        User user = userService.getCurrentUser();
        if (user == null) {
            ModelAndView mav = new ModelAndView("redirect:/login");
            mav.addObject("error", "You must be logged in to post an answer.");
            return mav;
        }

        UserThread thread = userThreadService.findById(threadId);
        if (thread == null) {
            ModelAndView mav = new ModelAndView("redirect:/");
            mav.addObject("error", "Thread not found.");
            return mav;
        }

        if (thread.getIsClosed()) {
            ModelAndView mav = threadView(threadId, page, order, reportForm, reportErrors, form, errors);
            mav.addObject("showModal", true);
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

        User user = userService.getCurrentUser();
        if (user != null) {
            UserThread thread = userThreadService.findById(threadId);
            if (thread != null) {
                userReportsService.reportUserThread(user, thread, reportForm.getReportBody());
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

        User user = userService.getCurrentUser();
        if (user != null) {
            UserAnswer answer = userAnswerService.findById(answerId);
            if (answer != null) {
                userReportsService.reportUserAnswer(user, answer, reportForm.getReportBody());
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
        UserThread thread = userThreadService.findById(threadId);

        if (thread == null) {
            return new ModelAndView("redirect:/");
        }

        Pagination<UserAnswer> pagination = getThreadAnswers(order, thread, page);

        User user = userService.getCurrentUser();

        List<Long> upvotedAnswers;

        boolean ownsThread;

        if (user != null) {
            upvotedAnswers = userAnswerService.getUpvotedAnswersIds(user, thread);
            ownsThread = user.getUsername().equals(thread.getOwner()) || user.isAdmin()
                    || user.isRootAdmin();
        } else {
            upvotedAnswers = Collections.emptyList();
            ownsThread = false;
        }

        mav.addObject("ownsThread", ownsThread);

        mav.addObject("thread", thread);
        mav.addObject("answers", pagination.getContent());

        mav.addObject("upvotedAnswers", upvotedAnswers);
        mav.addObject("user_replied", user != null && userAnswerService.hasReplied(thread, user));

        mav.addObject("pagination", pagination);
        mav.addObject("errors", errors);
        mav.addObject("showModal", false);

        return mav;
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/close", method = RequestMethod.POST)
    public ModelAndView threadClose(@PathVariable long threadId) {
        final UserThread thread = userThreadService.findById(threadId);
        userThreadService.closeThread(thread);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/delete", method = RequestMethod.POST)
    public ModelAndView threadDelete(@PathVariable long threadId) {
        final UserThread thread = userThreadService.findById(threadId);
        userThreadService.deleteThread(thread);
        return new ModelAndView("redirect:/?deleted");
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/selectAnswer", method = RequestMethod.POST)
    public ModelAndView threadViewPost(@PathVariable long threadId,
            @RequestParam("selectedAnswer") long selectedAnswer,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult errors) {

        UserThread thread = userThreadService.findById(threadId);
        UserAnswer answer = userAnswerService.findById(selectedAnswer);

        if (answer != null && thread != null && Objects.equals(answer.getThread(), thread)
                && answer.getLevel() == 0) {
            userThreadService.markCorrect(thread, answer);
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

        UserAnswer answer = userAnswerService.findById(upvotedAnswer);
        User user = userService.getCurrentUser();

        if (answer != null && user != null) {
            try {
                userAnswerService.upVote(user, answer);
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

        UserAnswer answer = userAnswerService.findById(upvotedAnswer);
        User user = userService.getCurrentUser();

        if (answer != null && user != null) {
            try {
                userAnswerService.removeVote(user, answer);
            } catch (Exception e) {
                return new ModelAndView("redirect:/success");
            }
        }

        return new ModelAndView("redirect:/success");
    }
}
