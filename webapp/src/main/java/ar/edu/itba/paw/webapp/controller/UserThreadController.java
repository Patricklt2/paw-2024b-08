package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
public class UserThreadController {

    private final UserThreadService userThreadService;
    private final UserAnswerService userAnswerService;

    public UserThreadController(UserAnswerService userAnswerService, UserThreadService userThreadService) {
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path = "/thread/{threadId}", method = RequestMethod.GET)
    public ModelAndView threadView(@PathVariable long threadId) {
        ModelAndView mav = new ModelAndView("userthread");
        UserThread thread = userThreadService.findById(threadId).isPresent()
                ? userThreadService.findById(threadId).get() : null;

        if (thread == null) {
            return new ModelAndView("redirect:/");
        }

        List<UserAnswer> answerList = userAnswerService.findByThread(thread);

        mav.addObject("thread", thread);
        mav.addObject("answers", answerList);
        return mav;
    }

    @RequestMapping(path = "/thread/{threadId}", method = RequestMethod.POST)
    public ModelAndView threadViewPost(@PathVariable long threadId, @RequestParam("selectedAnswer") long selectedAnswer) {

        Optional<UserThread> thread = userThreadService.findById(threadId);
        Optional<UserAnswer> answer = userAnswerService.findById(selectedAnswer);

        if (answer.isPresent() && thread.isPresent()) {
            userThreadService.markCorrect(thread.get(), answer.get());
        }
        return threadView(threadId);
    }
}
