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
    public ModelAndView adminPanelUsers(@RequestParam(defaultValue = "") String userQuery) {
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
        userService.blockUser(id);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/makeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersMakeAdmin(@RequestParam(defaultValue = "1") Integer page, @RequestParam("id") Integer id) {
        userService.makeAdmin(id);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/removeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersRemoveAdmin(@RequestParam(defaultValue = "1") Integer page, @RequestParam("id") Integer id) {
        userService.removeAdmin(id);
        return new ModelAndView("redirect:/success");
    }


    @RequestMapping(path = "/blockedUsers", method = RequestMethod.GET)
    public ModelAndView adminPanelBlockedUsers(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int up = getSanitizedPage(page);
        Pagination<User> pagination = userService.getAllBlockedUsersPaginated(up, PAGE_SIZE);
        mav.addObject("current_view", "blockedUsers");
        mav.addObject("up", getSanitizedPage(up));
        mav.addObject("blocked_users", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/blockedUsers/unblock", method = RequestMethod.POST)
    public ModelAndView adminPanelBlockedUsersUnblock(@RequestParam("id") Long id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {
        userService.unblockUser(id);
        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Thread

    @RequestMapping(path = "/reports/threads", method = RequestMethod.GET)
    public ModelAndView adminPanelThreadReports(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int tp = getSanitizedPage(page);
        mav.addObject("current_view", "threads");
        mav.addObject("tp", getSanitizedPage(tp));
        Pagination<UserThreadReport> pagination = userThreadService.getOpenThreadReportsPaginated(tp, PAGE_SIZE);
        mav.addObject("thread_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/threads/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAcceptAndBlock(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserThreadReport> report = userThreadService.getThreadReportById(id);
        if (report.isPresent()) {
            UserThread thread = report.get().getReportedThread();
            userThreadService.hideThreadById(thread.getId());
            Optional<User> owner = userService.findByUsername(thread.getOwner());
            if (owner.isPresent()) {
                userService.blockUser(owner.get().getId());
                userThreadService.setReportStatus(report.get(), ReportStatus.APPROVED);
            }
        }

        return new ModelAndView("redirect:/success");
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

        return new ModelAndView("redirect:/success");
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

        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Answer

    @RequestMapping(path = "/reports/answers", method = RequestMethod.GET)
    public ModelAndView adminPanelAnswerReports(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int ap = getSanitizedPage(page);
        mav.addObject("current_view", "answers");
        mav.addObject("ap", getSanitizedPage(ap));
        Pagination<UserAnswerReport> pagination = userAnswerService.getAllAnswerReportsPaginated(ap, PAGE_SIZE);
        mav.addObject("answer_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/answers/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswersReportsAcceptAndBlock(@RequestParam("id") Integer id,
                                                              @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                              @RequestParam(defaultValue = "1") Integer ap) {

        Optional<UserAnswerReport> report = userAnswerService.getAnswerReportById(id);
        if (report.isPresent()) {
            UserAnswer answer = report.get().getReportedAnswer();
            userAnswerService.hideAnswerById(answer.getId());
            userService.blockUser(answer.getUser().getId());
            userAnswerService.setReportStatus(report.get(), ReportStatus.APPROVED);
        }

        return new ModelAndView("redirect:/success");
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

        return new ModelAndView("redirect:/success");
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

        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Utilities

    private int getSanitizedPage(Integer page) {
        return page != null && page > 0 ? page : 1;
    }

    // #endregion
}
