package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.config.TestConfig;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import java.util.Objects;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:articles.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
@Sql(scripts = "classpath:upvotes.sql")
public class UserReportJpaDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserReportsJpaDao reportsJpaDao;

    @Before
    public void setup() {
        em.clear();
        JpaTestUtils.Preexisting.setup();
    }

    @Test
    public void testReportUserThread() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserThread thread = JpaTestUtils.Preexisting.Threads.FULL;

        final UserThreadReport report = reportsJpaDao.reportUserThread(user, thread,
                "I made such a good thread I'm reporting myself");

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(thread, report.getReportedThread());

        Assert.assertEquals(1,
                JpaTestUtils.countRowsInTableWhere(em, "thread_reports",
                        "thread_id = " + thread.getId() + " AND user_id = " + user.getId()));
    }

    @Test
    public void testGetThreadReportById() {
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.REMAINS;

        final UserThreadReport maybeReport = reportsJpaDao.findThreadReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    @Ignore
    public void testGetAllThreadReportsPaginated() {
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = reportsJpaDao.getAllThreadReportsPaginated(0, 10);

        Assert.assertEquals(4, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report));
    }

    @Test
    public void testGetOpenThreadReportsPaginated() {
        // Open doesn't include hidden threads
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.TESTING;

        final Pagination<UserThreadReport> reports = reportsJpaDao.getOpenThreadReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    @Ignore
    public void testGetApprovedThreadReportsPaginated() {
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = reportsJpaDao.getApprovedThreadReportsPaginated(0, 10);

        Assert.assertEquals(0, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetRejectedThreadReportsPaginated() {
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.BOTTI_INTRO;
        final UserThreadReport r2 = JpaTestUtils.Preexisting.Reports.Threads.CHAOS;
        final UserThreadReport r3 = JpaTestUtils.Preexisting.Reports.Threads.DESTROY;

        final Pagination<UserThreadReport> reports = reportsJpaDao.getRejectedThreadReportsPaginated(0, 10);

        Assert.assertEquals(3, reports.getTotal());
        Assert.assertEquals(report,
                reports.getContent().stream().filter(e -> Objects.equals(report.getId(), e.getId())).findFirst().get());
        Assert.assertEquals(r2,
                reports.getContent().stream().filter(e -> Objects.equals(r2.getId(), e.getId())).findFirst().get());
        Assert.assertEquals(r3,
                reports.getContent().stream().filter(e -> Objects.equals(r3.getId(), e.getId())).findFirst().get());
    }

    @Test
    public void testGetThreadReportsToUserIdPaginated() {
        final User user = JpaTestUtils.Preexisting.Users.BOT;
        final UserThreadReport remains = JpaTestUtils.Preexisting.Reports.Threads.REMAINS;
        final UserThreadReport real = JpaTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = reportsJpaDao.getThreadReportsToUserPaginated(user, 0, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(remains, reports.getContent().getFirst());
        Assert.assertEquals(real, reports.getContent().getLast());
    }

    @Test
    public void testSetReportStatus() {
        final UserThreadReport report = JpaTestUtils.Preexisting.Reports.Threads.TESTING;

        reportsJpaDao.setReportStatus(report, ReportStatus.Type.APPROVED.get());

        final long count = JpaTestUtils.countRowsInTableWhere(em, "answer_reports",
                "id = " + report.getId() + " AND report_status = 2");

        Assert.assertEquals(1, count);
    }

    @Test
    @Ignore
    public void testGetAllAnswerReportsPaginated() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.REAL;

        final Pagination<UserAnswerReport> reports = reportsJpaDao.getAllAnswerReportsPaginated(0, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report));
    }

    @Test
    @Ignore
    public void testGetApprovedAnswerReportsPaginated() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.REAL;

        final Pagination<UserAnswerReport> reports = reportsJpaDao.getApprovedAnswerReportsPaginated(0, 10);

        Assert.assertEquals(0, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetOpenAnswerReportsPaginated() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        final Pagination<UserAnswerReport> reports = reportsJpaDao.getOpenAnswerReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetRejectedAnswerReportsPaginated() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.CHAOS;

        final Pagination<UserAnswerReport> reports = reportsJpaDao.getRejectedAnswerReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testReportUserAnswer() {
        final User user = JpaTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JpaTestUtils.Preexisting.Answers.RIGHT;
        final String reason = "This answer is too right";

        final UserAnswerReport report = reportsJpaDao.reportUserAnswer(user, answer, reason);

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(answer, report.getReportedAnswer());
        Assert.assertEquals(reason, report.getReportReason());

        final long count = JpaTestUtils.countRowsInTableWhere(em, "answer_reports",
                "user_id = " + user.getId() + " AND answer_id = " + answer.getId());

        Assert.assertEquals(1, count);
    }

    @Test
    public void testGetAnswerReportById() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.REAL;

        final UserAnswerReport maybeReport = reportsJpaDao.findAnswerReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAnswerReportByIdThatHasRepliesAndWontMakeMeCryTooMuch() {
        final UserAnswerReport report = JpaTestUtils.Preexisting.Reports.Answers.CHAOS;

        final UserAnswerReport maybeReport = reportsJpaDao.findAnswerReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAnswerReportsToUserIdPaginated() {
        final User user = JpaTestUtils.Preexisting.Users.BOT;
        final UserAnswerReport report1 = JpaTestUtils.Preexisting.Reports.Answers.REAL;
        final UserAnswerReport report2 = JpaTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        final Pagination<UserAnswerReport> reports = reportsJpaDao.getAnswerReportsToUserPaginated(user, 0, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(report1, reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report1.getId())).findFirst().orElse(null));
        Assert.assertEquals(report2, reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report2.getId())).findFirst().orElse(null));
    }

    @Test
    public void testReportUserArticle() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserArticle article = JpaTestUtils.Preexisting.Articles.AUTOMATON_WARFARE;

        final UserArticleReport report = reportsJpaDao.report(user, article,
                "Automatons are not allowed");

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(article, report.getReportedArticle());

        Assert.assertEquals(2,
                JpaTestUtils.countRowsInTableWhere(em, "article_reports",
                        "article_id = " + article.getId() + " AND user_id = " + user.getId()));
    }

    @Test
    public void testGetArticleReportById() {
        final UserArticleReport report = JpaTestUtils.Preexisting.Reports.Articles.AUTOMATON_WARFARE_APPROVED;

        final UserArticleReport maybeReport = reportsJpaDao.findArticleReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAllArticleReportsPaginated() {
        final UserArticleReport report = JpaTestUtils.Preexisting.Reports.Articles.AUTOMATON_WARFARE_APPROVED;

        final Pagination<UserArticleReport> reports = reportsJpaDao.getAllArticleReportsPaginated(0, 10);

        Assert.assertEquals(3, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report));
    }

    @Test
    public void testGetOpenArticleReportsPaginated() {
        // Open doesn't include hidden threads
        final UserArticleReport report = JpaTestUtils.Preexisting.Reports.Articles.REPUBLIC_MANIFEST_PENDING;

        final Pagination<UserArticleReport> reports = reportsJpaDao.getOpenArticleReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetApprovedArticleReportsPaginated() {
        final UserArticleReport report = JpaTestUtils.Preexisting.Reports.Articles.AUTOMATON_WARFARE_APPROVED;

        final Pagination<UserArticleReport> reports = reportsJpaDao.getApprovedArticleReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetRejectedArticleReportsPaginated() {
        final UserArticleReport r3 = JpaTestUtils.Preexisting.Reports.Articles.REPUBLIC_MANIFEST_REJECTED;

        final Pagination<UserArticleReport> reports = reportsJpaDao.getRejectedArticleReportsPaginated(0, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(r3, reports.getContent().getFirst());
    }

    @Test
    public void testGetArticleReportsToUserIdPaginated() {
        final User HUMAN = JpaTestUtils.Preexisting.Users.HUMAN;

        final UserArticleReport remains = JpaTestUtils.Preexisting.Reports.Articles.REPUBLIC_MANIFEST_PENDING;
        final UserArticleReport real = JpaTestUtils.Preexisting.Reports.Articles.REPUBLIC_MANIFEST_REJECTED;

        final Pagination<UserArticleReport> reports = reportsJpaDao.getArticleReportsToUserPaginated(HUMAN, 0, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(real, reports.getContent().getFirst());
        Assert.assertEquals(remains, reports.getContent().getLast());
    }
}
