package ar.edu.itba.paw.webapp.controller.old;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.services.UserReportsService;
import ar.edu.itba.paw.services.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/admin")
public class AdminPanelController {
    private final UserService userService;
    private final UserReportsService userReportsService;

    @Autowired
    public AdminPanelController(UserService userService, UserReportsService userReportsService) {
        this.userService = userService;
        this.userReportsService = userReportsService;
    }

    private static final int PAGE_SIZE = 15;

    // #region User

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView adminPanel() {
        return new ModelAndView("redirect:/admin/users");
    }

    @RequestMapping(path = "/users", method = RequestMethod.GET)
    public ModelAndView adminPanelUsers(@RequestParam(defaultValue = "") String userQuery,
            @RequestParam(defaultValue = "1") Integer page) {
        if (page < 1) {
            page = 1;
        }

        ModelAndView mav = new ModelAndView("userAdmin");
        mav.addObject("current_view", "users");

        if (!userQuery.isEmpty()) {
            List<User> userMatches = userService.searchUsersByText(userQuery);
            mav.addObject("userMatches", userMatches);

            User currentUser = userService.getCurrentUser();
            if (Objects.nonNull(currentUser)) {
                mav.addObject("user_data", currentUser);
            }
        }

        else {
            Pagination<User> userList = userService.getAllUsersPaginated(page, 15);
            mav.addObject("usersList", userList);
        }

        return mav;
    }

    @RequestMapping(path = "/users/block", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersBlock(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam("id") Integer id) {
        final User user = userService.findById(id);
        userService.blockUser(user);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/makeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersMakeAdmin(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam("id") Integer id) {
        final User user = userService.findById(id);
        userService.makeAdmin(user);
        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/users/removeAdmin", method = RequestMethod.POST)
    public ModelAndView adminPanelUsersRemoveAdmin(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam("id") Integer id) {
        final User user = userService.findById(id);
        userService.removeAdmin(user);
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
        final User user = userService.findById(id);
        userService.unblockUser(user);
        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Thread

    @RequestMapping(path = "/{username}/reports/threads", method = RequestMethod.GET)
    public ModelAndView adminPanelReportHistoryThreads(@RequestParam(defaultValue = "1") Integer page,
            @PathVariable String username) {
        ModelAndView mav = new ModelAndView("userAdmin");
        User user = userService.findByUsername(username);

        final int tp = getSanitizedPage(page);
        mav.addObject("current_view", "threadsHistory");
        mav.addObject("tp", getSanitizedPage(tp));
        mav.addObject("user", user);
        Pagination<UserThreadReport> pagination = userReportsService.getThreadReportsToUserPaginated(user, tp,
                PAGE_SIZE);
        mav.addObject("thread_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/threads", method = RequestMethod.GET)
    public ModelAndView adminPanelThreadReports(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int tp = getSanitizedPage(page);
        mav.addObject("current_view", "threads");
        mav.addObject("tp", getSanitizedPage(tp));
        Pagination<UserThreadReport> pagination = userReportsService.getOpenThreadReportsPaginated(tp, PAGE_SIZE);
        mav.addObject("thread_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/threads/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAcceptAndBlock(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        UserThreadReport report = userReportsService.getThreadReportById(id);
        if (Objects.nonNull(report)) {
            userReportsService.acceptHideAndBlockUserThreadReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/threads/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsAccept(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        UserThreadReport report = userReportsService.getThreadReportById(id);
        if (Objects.nonNull(report)) {
            userReportsService.acceptAndHideUserThreadReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/threads/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelThreadReportsReject(@RequestParam("id") Integer id,
            @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
            @RequestParam(defaultValue = "1") Integer ap) {

        UserThreadReport report = userReportsService.getThreadReportById(id);
        if (Objects.nonNull(report)) {
            userReportsService.rejectUserThreadReport(report);
        }

        return new ModelAndView("redirect:/success");
    }


    @RequestMapping(path = "blocked/threads", method = RequestMethod.GET)
    public ModelAndView adminPanelBlockedThreads(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");

        final int bp = getSanitizedPage(page);
        Pagination<UserThreadReport> reports = userReportsService.getApprovedThreadReportsPaginated(bp, PAGE_SIZE);
        mav.addObject("current_view", "blockedThreads");
        mav.addObject("thread_reports", reports.getContent());
        mav.addObject("pagination", reports);
        return mav;
    }

    @RequestMapping(path = "blocked/threads/unblock", method = RequestMethod.POST)
    public ModelAndView adminPanelBlockedThreadsUnblock(@RequestParam("id") Integer id) {
        UserThreadReport report = userReportsService.getThreadReportById(id);
        userReportsService.rejectAndUnhideUserThreadReport(report);

        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Answer

    @RequestMapping(path = "/{username}/reports/answers", method = RequestMethod.GET)
    public ModelAndView adminPanelUserReportHistoryAnswer(@RequestParam(defaultValue = "1") Integer page,
                                                          @PathVariable String username) {
        ModelAndView mav = new ModelAndView("userAdmin");
        User user = userService.findByUsername(username);

        final int ap = getSanitizedPage(page);
        mav.addObject("current_view", "answersHistory");
        mav.addObject("ap", getSanitizedPage(ap));
        mav.addObject("user", user);
        Pagination<UserAnswerReport> pagination = userReportsService.getAnswerReportsToUserPaginated(user, ap,
                PAGE_SIZE);
        mav.addObject("answer_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/answers", method = RequestMethod.GET)
    public ModelAndView adminPanelAnswerReports(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int ap = getSanitizedPage(page);
        mav.addObject("current_view", "answers");
        mav.addObject("ap", getSanitizedPage(ap));
        Pagination<UserAnswerReport> pagination = userReportsService.getOpenAnswerReportsPaginated(ap, PAGE_SIZE);
        mav.addObject("answer_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/answers/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswersReportsAcceptAndBlock(@RequestParam("id") Integer id,
                                                               @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                               @RequestParam(defaultValue = "1") Integer ap) {

        UserAnswerReport report = userReportsService.getAnswerReportById(id);
        if (Objects.nonNull(report)) {
            userReportsService.acceptHideAndBlockUserAnswerReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/answers/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsAccept(@RequestParam("id") Integer id,
                                                      @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                      @RequestParam(defaultValue = "1") Integer ap) {

        UserAnswerReport report = userReportsService.getAnswerReportById(id);

        if (Objects.nonNull(report)) {
            userReportsService.acceptAndHideUserAnswerReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/answers/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelAnswerReportsReject(@RequestParam("id") Integer id,
                                                      @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                      @RequestParam(defaultValue = "1") Integer ap) {

        UserAnswerReport report = userReportsService.getAnswerReportById(id);

        if (Objects.nonNull(report)) {
            userReportsService.rejectUserAnswerReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "blocked/answers", method = RequestMethod.GET)
    public ModelAndView adminPanelBlockedAnswers(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");

        final int bp = getSanitizedPage(page);
        Pagination<UserAnswerReport> reports = userReportsService.getApprovedAnswerReportsPaginated(bp, PAGE_SIZE);
        mav.addObject("current_view", "blockedAnswers");
        mav.addObject("answer_reports", reports.getContent());
        mav.addObject("pagination", reports);
        return mav;
    }

    @RequestMapping(path = "blocked/answers/unblock", method = RequestMethod.POST)
    public ModelAndView adminPanelBlockedAnswersUnblock(@RequestParam("id") Integer id) {
        UserAnswerReport report = userReportsService.getAnswerReportById(id);
        userReportsService.rejectAndUnhideUserAnswerReport(report);

        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Article

    @RequestMapping(path = "/{username}/reports/articles", method = RequestMethod.GET)
    public ModelAndView adminPanelUserReportHistoryArticles(@RequestParam(defaultValue = "1") Integer page,
                                                            @PathVariable String username) {
        ModelAndView mav = new ModelAndView("userAdmin");
        User user = userService.findByUsername(username);

        final int ap = getSanitizedPage(page);
        mav.addObject("current_view", "articlesHistory");
        mav.addObject("ap", getSanitizedPage(ap));
        mav.addObject("user", user);
        Pagination<UserArticleReport> pagination = userReportsService.getArticleReportsToUserPaginated(user, ap,
                PAGE_SIZE);
        mav.addObject("article_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/articles", method = RequestMethod.GET)
    public ModelAndView adminPanelArticlesReports(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");
        final int ap = getSanitizedPage(page);
        mav.addObject("current_view", "articles");
        mav.addObject("ap", getSanitizedPage(ap));
        Pagination<UserArticleReport> pagination = userReportsService.getOpenArticleReportsPaginated(ap, PAGE_SIZE);
        mav.addObject("article_reports", pagination.getContent());
        mav.addObject("pagination", pagination);
        return mav;
    }

    @RequestMapping(path = "/reports/articles/acceptAndBlock", method = RequestMethod.POST)
    public ModelAndView adminPanelArticleReportsAcceptAndBlock(@RequestParam("id") Integer id,
                                                               @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                               @RequestParam(defaultValue = "1") Integer ap) {

        UserArticleReport report = userReportsService.getArticleReportById(id);
        if (Objects.nonNull(report)) {
            userReportsService.acceptAndHideUserArticleReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/articles/accept", method = RequestMethod.POST)
    public ModelAndView adminPanelArticleReportsAccept(@RequestParam("id") Integer id,
                                                       @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                       @RequestParam(defaultValue = "1") Integer ap) {

        UserArticleReport report = userReportsService.getArticleReportById(id);

        if (Objects.nonNull(report)) {
            userReportsService.acceptAndHideUserArticleReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/reports/articles/reject", method = RequestMethod.POST)
    public ModelAndView adminPanelArticleReportsReject(@RequestParam("id") Integer id,
                                                       @RequestParam(defaultValue = "1") Integer up, @RequestParam(defaultValue = "1") Integer tp,
                                                       @RequestParam(defaultValue = "1") Integer ap) {

        UserArticleReport report = userReportsService.getArticleReportById(id);

        if (Objects.nonNull(report)) {
            userReportsService.rejectUserArticleReport(report);
        }

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "blocked/articles", method = RequestMethod.GET)
    public ModelAndView adminPanelBlockedArticles(@RequestParam(defaultValue = "1") Integer page) {
        ModelAndView mav = new ModelAndView("userAdmin");

        final int bp = getSanitizedPage(page);
        Pagination<UserArticleReport> reports = userReportsService.getApprovedArticleReportsPaginated(bp, PAGE_SIZE);
        mav.addObject("current_view", "blockedArticles");
        mav.addObject("article_reports", reports.getContent());
        mav.addObject("pagination", reports);
        return mav;
    }

    @RequestMapping(path = "blocked/articles/unblock", method = RequestMethod.POST)
    public ModelAndView adminPanelBlockedArticlesUnblock(@RequestParam("id") Integer id) {
        UserArticleReport report = userReportsService.getArticleReportById(id);
        userReportsService.rejectAndUnhideUserArticleReport(report);

        return new ModelAndView("redirect:/success");
    }

    // #endregion

    // #region Utilities

    private int getSanitizedPage(Integer page) {
        return page != null && page > 0 ? page : 1;
    }

    // #endregion
}
