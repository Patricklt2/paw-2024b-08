package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.services.UserAnswerService;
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
@RequestMapping("/admin")
public class AdminPanelController {
    private final UserService userService;
    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;

    @Autowired
    public AdminPanelController(UserService userService, UserAnswerService userAnswerService,
            UserThreadService userThreadService) {
        this.userService = userService;
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
    }

    private static final int PAGE_SIZE = 15;

    // #region User

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView adminPanel() {
        return new ModelAndView("redirect:/admin/users");
    }

    @RequestMapping(path = "/users", method = RequestMethod.GET)
    public ModelAndView adminPanelUsers(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "") String userQuery) {
        ModelAndView mav = new ModelAndView("userAdmin");
        mav.addObject("current_view", "users");
        if (!userQuery.isEmpty()) {
            Optional<User> user = userService.findByUsername(userQuery);
            if (user.isPresent()) {
                mav.addObject("user", user.get());
                mav.addObject("isAdmin", user.get().isAdmin());
                mav.addObject("isRootAdmin", user.get().isRootAdmin());
                mav.addObject("isBlocked", user.get().isBlocked());
                Optional<User> currentUser = userService.getCurrentUser();
                currentUser.ifPresent(value -> mav.addObject("isCurrentUserRootAdmin", value.isRootAdmin()));
            } else {
                mav.addObject("user", null);
            }
        }
        return mav;
    }

    @RequestMapping(path = "/users/block", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersBlock(@RequestParam(defaultValue = "1") Integer page, @RequestParam("id") Integer id) {
        userService.setUserRole(id, Roles.BLOCKED);
        userService.removeUserRole(id, Roles.USER);
        userService.removeUserRole(id, Roles.ADMIN);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/makeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersMakeAdmin(@RequestParam(defaultValue = "1") Integer page, @RequestParam("id") Integer id) {
        userService.removeUserRole(id, Roles.BLOCKED);
        userService.setUserRole(id, Roles.USER);
        userService.setUserRole(id, Roles.ADMIN);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/removeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersRemoveAdmin(@RequestParam(defaultValue = "1") Integer page, @RequestParam("id") Integer id) {
        userService.removeUserRole(id, Roles.ADMIN);
        return new ModelAndView("redirect:/success");
    }


    @RequestMapping(path = "/blockedUsers", method = RequestMethod.GET)
    public ModelAndView adminPanelBlockedUsers(@RequestParam(defaultValue = "1") Integer up,
            @RequestParam(defaultValue = "1") Integer tp, @RequestParam(defaultValue = "1") Integer ap) {
        return setPanelsData(new ModelAndView("userAdmin"), "blockedUsers", up, tp, ap);
    }

    @RequestMapping(path = "/blockedUsers/unblock", method = RequestMethod.POST)
    public ModelAndView adminPanelBlockedUsersUnblock(@RequestParam("id") Long id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {
        userService.removeUserRole(id, Roles.BLOCKED);
        userService.setUserRole(id, Roles.USER);
        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Thread

    @RequestMapping(path = "/reports/threads", method = RequestMethod.GET)
    public ModelAndView adminPanelThreadReports(@RequestParam(defaultValue = "1") Integer up,
            @RequestParam(defaultValue = "1") Integer tp, @RequestParam(defaultValue = "1") Integer ap) {
        return setPanelsData(new ModelAndView("userAdmin"), "threads", up, tp, ap);
    }

    @RequestMapping(path = "/reports/threads/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAcceptAndBlock(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserThreadReport> report = userThreadService.getThreadReportById(id);
        if (report.isPresent()) {
            UserThread thread = report.get().getReportedThread();
            userThreadService.hideThreadById(thread.getId());
            userService.setUserRole(thread.getUser().getId(), Roles.BLOCKED);
            userThreadService.setReportStatus(report.get(), ReportStatus.APPROVED);
        }

        return adminPanelThreadReports(up, tp, ap);
    }

    @RequestMapping(path = "/reports/threads/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAccept(@RequestParam("id") Integer id,
                                                      @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                      @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserThreadReport> report = userThreadService.getThreadReportById(id);
        if (report.isPresent()) {
            UserThread thread = report.get().getReportedThread();
            userThreadService.hideThreadById(thread.getId());
            userThreadService.setReportStatus(report.get(), ReportStatus.APPROVED);
        }

        return adminPanelThreadReports(up, tp, ap);
    }

    @RequestMapping(path = "/reports/threads/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsReject(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserThreadReport> report = userThreadService.getThreadReportById(id);
        if (report.isPresent()) {
            UserThread thread = report.get().getReportedThread();
            userThreadService.setReportStatus(report.get(), ReportStatus.REJECTED);
        }

        return adminPanelThreadReports(up, tp, ap);
    }

    // #endregion

    // #region Answer

    @RequestMapping(path = "/reports/answers", method = RequestMethod.GET)
    public ModelAndView adminPanelAnswerReports(@RequestParam(defaultValue = "1") Integer up,
            @RequestParam(defaultValue = "1") Integer tp, @RequestParam(defaultValue = "1") Integer ap) {
        return setPanelsData(new ModelAndView("userAdmin"), "answers", up, tp, ap);
    }

    @RequestMapping(path = "/reports/answers/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswersReportsAcceptAndBlock(@RequestParam("id") Integer id,
                                                              @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                              @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserAnswerReport> report = userAnswerService.getAnswerReportById(id);
        if (report.isPresent()) {
            UserAnswer answer = report.get().getReportedAnswer();
            userAnswerService.hideAnswerById(answer.getId());
            userService.setUserRole(answer.getUser().getId(), Roles.BLOCKED);
            userAnswerService.setReportStatus(report.get(), ReportStatus.APPROVED);
        }

        return adminPanelThreadReports(up, tp, ap);
    }

    @RequestMapping(path = "/reports/answers/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsAccept(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserAnswerReport> report = userAnswerService.getAnswerReportById(id);

        if (report.isPresent()) {
            UserAnswer answer = report.get().getReportedAnswer();
            userAnswerService.hideAnswerById(answer.getId());
            userAnswerService.setReportStatus(report.get(), ReportStatus.APPROVED);
        }

        return adminPanelAnswerReports(up, tp, ap);
    }

    @RequestMapping(path = "/reports/answers/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsReject(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserAnswerReport> report = userAnswerService.getAnswerReportById(id);

        if (report.isPresent()) {
            UserAnswer answer = report.get().getReportedAnswer();
            userAnswerService.hideAnswerById(answer.getId());
            userAnswerService.setReportStatus(report.get(), ReportStatus.REJECTED);
        }

        return adminPanelAnswerReports(up, tp, ap);
    }

    // #endregion

    // #region Utilities

    private int getSanitizedPage(Integer page) {
        return page != null && page > 0 ? page : 1;
    }

    private ModelAndView setPagingParams(final ModelAndView mav, final Integer up, final Integer tp, final Integer ap) {
        mav.addObject("up", getSanitizedPage(up));
        mav.addObject("tp", getSanitizedPage(tp));
        mav.addObject("ap", getSanitizedPage(ap));
        return mav;
    }

    private ModelAndView setPanelsData(final ModelAndView mav, final String current, final Integer usersPage,
            final Integer threadsPage, final Integer answersPage) {
        final Integer up = getSanitizedPage(usersPage);
        final Integer tp = getSanitizedPage(threadsPage);
        final Integer ap = getSanitizedPage(answersPage);

        mav.addObject("current_view", current);
        switch(current) {
            case "blockedUsers":
                mav.addObject("blocked_users", userService.getAllBlockedUsersPaginated(up, PAGE_SIZE).getContent());
                break;
            case "threads":
                mav.addObject("thread_reports", userThreadService.getOpenThreadReportsPaginated(tp, PAGE_SIZE).getContent());
                break;
            case "answers":
                mav.addObject("answer_reports", userAnswerService.getOpenAnswerReportsPaginated(ap, PAGE_SIZE).getContent());
                break;
        }
        setPagingParams(mav, up, tp, ap);

        return mav;
    }

    // #endregion
}
