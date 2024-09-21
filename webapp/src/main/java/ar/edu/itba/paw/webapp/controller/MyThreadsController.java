package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
public class MyThreadsController {

    private final UserService userService;
    private final UserThreadService userThreadService;

    @Autowired
    public MyThreadsController(UserService userService, UserThreadService userThreadService) {
        this.userService = userService;
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path="/myThreads", method= RequestMethod.GET)
    public ModelAndView myThreads(@RequestParam(defaultValue = "1") Integer page) {

        if (page <= 0) {
            page = 1;
        }

        Optional<User> user = userService.getCurrentUser();

        if (user.isEmpty()) {
            return new ModelAndView("redirect:/");
        }

        final ModelAndView mav = new ModelAndView("myThreads");

        Pagination<UserThread> pagination = userThreadService.findByUserPaginated(user.get(), page, 15);

        if (page != 1 && pagination.getContent().isEmpty()) {
            pagination = userThreadService.findByUserPaginated(user.get(), 1, 15);
        }

        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }
}
