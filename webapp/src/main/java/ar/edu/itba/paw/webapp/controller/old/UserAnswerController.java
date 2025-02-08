package ar.edu.itba.paw.webapp.controller.old;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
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

@Controller
public class UserAnswerController {

    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;
    private final UserService userService;
    private final int PAGE_SIZE = 20;

    @Autowired
    public UserAnswerController(UserAnswerService userAnswerService, UserThreadService userThreadService,
            UserService userService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userService = userService;
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/answer/{answerId:\\d+}", method = RequestMethod.GET)
    public ModelAndView answerDetail(@PathVariable Long answerId,
            @PathVariable Long threadId,
            @RequestParam(defaultValue = "1") Integer page,
            @ModelAttribute("reportForm") ReportForm reportForm,
            BindingResult reportErrors,
            @ModelAttribute("postAnswer") AnswerForm answerForm,
            BindingResult answerErrors) {
        if (page <= 0) {
            page = 1;
        }

        ModelAndView mav = new ModelAndView("userAnswer");

        UserAnswer originalAnswer = userAnswerService.findById(answerId);

        Pagination<UserAnswer> answerAnswers = userAnswerService.findByAnswerPaginated(originalAnswer, page,
                PAGE_SIZE);

        long tid = originalAnswer.getThread().getId();
        UserThread thread = userThreadService.findById(tid);

        User user = userService.getCurrentUser();

        List<Long> upvotedAnswers = Collections.emptyList();
        if (user != null) {
            upvotedAnswers = userAnswerService.getUpvotedAnswersIds(user, thread);
        }

        mav.addObject("thread", thread);
        mav.addObject("originalAnswer", originalAnswer);
        mav.addObject("answerAnswers", answerAnswers.getContent());
        mav.addObject("errors", answerErrors);
        mav.addObject("upvotedAnswers", upvotedAnswers);
        mav.addObject("pagination", answerAnswers);
        mav.addObject("user", user);

        return mav;
    }

    @RequestMapping(path = "/thread/{threadId:\\d+}/answer/{answerId:\\d+}/postAnswer", method = RequestMethod.POST)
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

        User user = userService.getCurrentUser();
        UserAnswer answer = userAnswerService.findById(answerId);

        userAnswerService.create(user, answer, answerForm.getBody(), answerForm.getAttachmentsBytes());

        answerForm.setBody("");
        return new ModelAndView("redirect:/success");
    }
}
