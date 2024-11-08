package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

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

import ar.edu.itba.paw.persistence.config.TestConfig;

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
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
public class UserThreadJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserThreadJdbcDao threadDao;

    private final String NEW_TITLE = "title";
    private final String NEW_BODY = "body";

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreateSimple() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(), List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertTrue(thread.getTags().isEmpty());
        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateTags() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertEquals(Set.of(tag), thread.getTags());
        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateAttachments() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Image img = JdbcTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(),
                List.of(img));

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertTrue(thread.getTags().isEmpty());
        Assert.assertEquals(Set.of(img.getId()), thread.getAttachments());
    }

    @Test
    public void testCreateFull() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Image img = JdbcTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of(img));

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertEquals(Set.of(tag), thread.getTags());
        Assert.assertEquals(Set.of(img.getId()), thread.getAttachments());
    }

    @Test
    public void testMarkCorrect() {
        final UserThread incorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserAnswer offtopic = JdbcTestUtils.Preexisting.Answers.OFFTOPIC;

        // The irony
        threadDao.markCorrect(incorrect, offtopic);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "threads",
                "id = " + incorrect.getId() + " AND correct = " + offtopic.getId()));
    }

    @Test
    public void testFindById() {
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        UserThread maybeThread = threadDao.find(full.getId());

        Assert.assertNotNull(maybeThread);
        Assert.assertEquals(full, maybeThread);
    }

    @Test
    public void testDeleteByThreadId() {
        final UserThread full = em.find(UserThread.class, JdbcTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.delete(full);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "threads_view",
                "id = " + full.getId() + " AND is_hidden = true"));
    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindByTagsIdsPaginatedAnswerCountAsc() {

    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindByTagsIdsPaginatedAnswerCountDesc() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByTagsIdsPaginatedAnswerCountDesc(List.of(tag.getId(), tag2.getId()), 1, 10).getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertEquals(thread, threads.getFirst());
    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindByTagsIdsPaginatedCreatedAtAsc() {

    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindByTagsIdsPaginatedCreatedAtDesc() {

    }

    @Test
    public void testFindByUserIdPaginatedAnswerCountAsc() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedAnswerCountAsc(user, 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.get(0));
        Assert.assertEquals(noCorrect, threads.get(1));
        Assert.assertEquals(full, threads.get(2));
    }

    @Test
    public void testFindByUserIdPaginatedAnswerCountDesc() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedAnswerCountDesc(user, 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtAsc() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedCreatedAtAsc(user, 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getLast());
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtDesc() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedCreatedAtDesc(user, 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetPaginatedAnswerCountAsc() {
        final UserThread spam = JdbcTestUtils.Preexisting.Threads.SPAM;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;

        List<UserThread> threads = threadDao.getPaginatedAnswerCountAsc(1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.getFirst());
        Assert.assertTrue(threads.indexOf(noCorrect) > threads.indexOf(spam));
    }

    @Test
    public void testGetPaginatedAnswerCountDesc() {
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedAnswerCountDesc(1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetPaginatedCreatedAtAsc() {
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedCreatedAtAsc(1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertTrue(threads.indexOf(full) > threads.indexOf(simple));
    }

    @Test
    public void testGetPaginatedCreatedAtDesc() {
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedCreatedAtDesc(1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertTrue(threads.indexOf(full) < threads.indexOf(simple));
    }

    @Test
    public void testHideThreadById() {
        final UserThread thread = em.find(UserThread.class, JdbcTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.hide(thread);

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testUnhideThreadById() {
        final UserThread thread = em.find(UserThread.class, JdbcTestUtils.Preexisting.Threads.SPAM.getId());

        threadDao.unhide(thread);

        Assert.assertEquals(0,
                JdbcTestUtils.countRowsInTableWhere(em, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testCloseThreadById() {
        final UserThread open = em.find(UserThread.class, JdbcTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.close(open);

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "thread_closed", "thread_id = " + open.getId()));
    }

    @Test(expected = InvalidEntryException.class)
    public void testOpenThreadById() {
        final UserThread thread = em.find(UserThread.class, JdbcTestUtils.Preexisting.Threads.SPAM.getId());

        threadDao.open(thread);
    }

    @Test
    public void testReportUserThread() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final UserThreadReport report = threadDao.reportUserThread(user, thread,
                "I made such a good thread I'm reporting myself");

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(thread, report.getReportedThread());

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "thread_reports",
                        "thread_id = " + thread.getId() + " AND user_id = " + user.getId()));
    }

    @Test
    public void testGetThreadReportById() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.REMAINS;

        final UserThreadReport maybeReport = threadDao.findThreadReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAllThreadReportsPaginated() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = threadDao.getAllThreadReportsPaginated(1, 10);

        Assert.assertEquals(6, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report));
    }

    @Test
    public void testGetOpenThreadReportsPaginated() {
        // Open doesn't include hidden threads
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.TESTING;

        final Pagination<UserThreadReport> reports = threadDao.getOpenThreadReportsPaginated(1, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetApprovedThreadReportsPaginated() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = threadDao.getApprovedThreadReportsPaginated(1, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetRejectedThreadReportsPaginated() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.BOTTI_INTRO;
        final UserThreadReport r2 = JdbcTestUtils.Preexisting.Reports.Threads.CHAOS;
        final UserThreadReport r3 = JdbcTestUtils.Preexisting.Reports.Threads.DESTROY;

        final Pagination<UserThreadReport> reports = threadDao.getRejectedThreadReportsPaginated(1, 10);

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
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserThreadReport remains = JdbcTestUtils.Preexisting.Reports.Threads.REMAINS;
        final UserThreadReport real = JdbcTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = threadDao.getThreadReportsToUserPaginated(user, 1, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(remains, reports.getContent().getFirst());
        Assert.assertEquals(real, reports.getContent().getLast());
    }

    @Test
    public void testSetReportStatus() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.TESTING;

        threadDao.setReportStatus(report, ReportStatus.Type.APPROVED.get());

        final long count = JdbcTestUtils.countRowsInTableWhere(em, "answer_reports",
                "id = " + report.getId() + " AND report_status = 2");

        Assert.assertEquals(1, count);
    }
}
