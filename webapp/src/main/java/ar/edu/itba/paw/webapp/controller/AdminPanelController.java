package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Report;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class AdminPanelController {

    private final UserService userService;
    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;

    @Autowired
    public AdminPanelController(UserService userService, UserAnswerService userAnswerService, UserThreadService userThreadService) {
        this.userService = userService;
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
    }

    @RequestMapping(path = "/adminPanel/users", method = RequestMethod.GET)
    public ModelAndView adminPanelUsers(@RequestParam(defaultValue = "1") Integer page) {

        if (page <= 0) {
            page = 1;
        }

        ModelAndView mav = new ModelAndView("adminPanelusers");

        Pagination<User> pagination = userService.getAllUsersPaginated(page, 15);

        if (page != 1 && pagination.getContent().isEmpty()) {
            pagination = userService.getAllUsersPaginated(1, 15);
        }

        mav.addObject("users", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/adminPanel/answerReports", method = RequestMethod.GET)
    public ModelAndView adminPanelAnswerReports(@RequestParam(defaultValue = "1") Integer page) {

        if (page <= 0) {
            page = 1;
        }

        //TODO: poner el jsp correcto
        ModelAndView mav = new ModelAndView("answerReports");

        Pagination<Report> pagination = userAnswerService.getAnswerReports(page, 15);

        if (page != 1 && pagination.getContent().isEmpty()) {
            pagination = userAnswerService.getAnswerReports(1, 15);
        }

        mav.addObject("answerReports", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/adminPanel/answerReports/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsAccept(@RequestParam("id") Integer id) {
        //TODO: implementar esto cuando existan los services
        return new ModelAndView("redirect:/adminPanel/answerReports");
    }

    @RequestMapping(path = "/adminPanel/answerReports/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsReject(@RequestParam("id") Integer id) {
        //TODO: implementar esto cuando existan los services
        return new ModelAndView("redirect:/adminPanel/answerReports");
    }

    @RequestMapping(path = "/adminPanel/threadReports", method = RequestMethod.GET)
    public ModelAndView adminPanelThreadReports(@RequestParam(defaultValue = "1") Integer page) {

        if (page <= 0) {
            page = 1;
        }

        //TODO: poner el jsp correcto
        ModelAndView mav = new ModelAndView("threadReports");

        Pagination<Report> pagination = userThreadService.getThreadReportsPaginated(page, 15);

        if (page != 1 && pagination.getContent().isEmpty()) {
            pagination = userThreadService.getThreadReportsPaginated(1, 15);
        }

        mav.addObject("threadReports", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/adminPanel/threadReports/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAccept(@RequestParam("id") Integer id) {
        //TODO: implementar esto cuando existan los services
        return new ModelAndView("redirect:/adminPanel/threadReports");
    }

    @RequestMapping(path = "/adminPanel/threadReports/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsReject(@RequestParam("id") Integer id) {
        //TODO: implementar esto cuando existan los services
        return new ModelAndView("redirect:/adminPanel/threadReports");
    }

}
