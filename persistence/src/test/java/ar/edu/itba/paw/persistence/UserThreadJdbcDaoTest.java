package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.*;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
public class UserThreadJdbcDaoTest {
    private final String NEW_TITLE = "title";
    private final String NEW_BODY = "body";

    @Autowired
    private UserThreadJdbcDao threadDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @BeforeClass
    public static void setupClass() {
    }

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreateSimple() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(), List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(user.getId().longValue(), thread.getUser().getId().longValue());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertTrue(thread.getTags().isEmpty());
        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateInvalidUser() throws SQLException {
        User invalid = new User(0, "fake@gmail.com");

        threadDao.create(invalid, NEW_TITLE, NEW_BODY, List.of(), List.of());
    }

    @Test
    public void testCreateTags() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(user.getId().longValue(), thread.getUser().getId().longValue());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertEquals(1, thread.getTags().size());
        Assert.assertEquals(tag.getId(), thread.getTags().get(0).getId());

        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateAttachments() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Image img = JdbcTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(),
                List.of(img));

        Assert.assertNotNull(thread);
        Assert.assertEquals(user.getId().longValue(), thread.getUser().getId().longValue());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertTrue(thread.getTags().isEmpty());

        Assert.assertEquals(1, thread.getAttachments().size());
        Assert.assertEquals(img.getId(), thread.getAttachments().get(0));
    }

    @Test
    public void testCreateFull() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Image img = JdbcTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of(img));

        Assert.assertNotNull(thread);
        Assert.assertEquals(user.getId().longValue(), thread.getUser().getId().longValue());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertEquals(1, thread.getTags().size());
        Assert.assertEquals(tag.getId(), thread.getTags().get(0).getId());

        Assert.assertEquals(1, thread.getAttachments().size());
        Assert.assertEquals(img.getId(), thread.getAttachments().get(0));
    }

    @Test
    public void testMarkCorrect() {
        final UserThread incorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserAnswer offtopic = JdbcTestUtils.Preexisting.Answers.OFFTOPIC;

        // The irony
        threadDao.markCorrect(incorrect, offtopic);

        Long correct = jdbcTemplate.query("SELECT correct FROM threads WHERE id = ?", (rs, rowNum) -> {
            return rs.getLong("correct");
        }, incorrect.getId()).getFirst();

        Assert.assertNotNull(correct);
        Assert.assertEquals(offtopic.getId(), correct);
    }

    @Test
    public void testFindById() {
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        Optional<UserThread> maybeThread = threadDao.findById(full.getId());

        Assert.assertTrue(maybeThread.isPresent());
        Assert.assertEquals(full, maybeThread.get());
    }

    @Test
    public void testGetPaginated() {
        Pagination<UserThread> pagThreads = threadDao.getPaginated(1, 10);

        Assert.assertEquals(3, pagThreads.getContent().size());
        Assert.assertEquals(JdbcTestUtils.Preexisting.Threads.FULL, pagThreads.getContent().getFirst());
    }

    @Test
    public void testGetPaginatedSmoll() {
        Pagination<UserThread> pagThreads = threadDao.getPaginated(1, 1);

        System.out.println(pagThreads.getContent());
        Assert.assertEquals(1, pagThreads.getContent().size());
        Assert.assertEquals(JdbcTestUtils.Preexisting.Threads.FULL, pagThreads.getContent().getFirst());
    }

    @Test
    public void testFindByUserIdPUser() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        Pagination<UserThread> pThreads = threadDao.findByUserIdPaginated(user.getId(), 1, 10);
        List<UserThread> threads = pThreads.getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), simple.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), noCorrect.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), full.getId())));

        Optional<UserThread> maybeFull = threads.stream()
                .filter(t -> Objects.equals(t.getId(), full.getId())).findFirst();

        Assert.assertArrayEquals(full.getTags().stream().map(Tag::getId).toArray(),
                maybeFull.get().getTags().stream().map(Tag::getId).toArray());
        Assert.assertArrayEquals(full.getAttachments().toArray(),
                maybeFull.get().getAttachments().toArray());
    }

    @Test
    public void testFindByUserIdPBotti() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.BOTTI;

        Pagination<UserThread> pThread = threadDao.findByUserIdPaginated(user.getId(), 1, 10);
        List<UserThread> threads = pThread.getContent();
        Assert.assertEquals(0, threads.size());
    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindByTagsIdsP() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        Pagination<UserThread> pThread = threadDao.findByTagsIdsPaginated(List.of(tag.getId()), 1, 10);
        List<UserThread> threads = pThread.getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), noCorrect.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), full.getId())));
    }

    @Test
    @Ignore("HSQLDB isn't compatible with the array operators from Postgres (https://www.postgresql.org/docs/9.1/functions-array.html)")
    public void testFindBy2TagsIdsP() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        Pagination<UserThread> pThreads = threadDao.findByTagsIdsPaginated(List.of(tag.getId(), tag2.getId()), 1, 10);
        List<UserThread> threads = pThreads.getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertTrue(threads.stream().findFirst().isPresent());
        Assert.assertTrue(threads.contains(full));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFindByNoTagsIdsP() {
        threadDao.findByTagsIdsPaginated(List.of(), 1, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFindByTagIdsWrongPageNum() {
        threadDao.findByTagsIdsPaginated(List.of(), 0, 10);
    }

    @Test
    public void testCloseThreadById() {
        final UserThread open = JdbcTestUtils.Preexisting.Threads.FULL;

        threadDao.closeThreadById(open.getId());

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "thread_closed", "thread_id = " + open.getId()));
    }

    @Test
    public void testDeleteByThreadId() {
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        threadDao.deleteByThreadId(full.getId());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "threads", "id = " + full.getId()));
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
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserIdPaginatedAnswerCountAsc(user.getId(), 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.get(0));
        Assert.assertEquals(noCorrect, threads.get(1));
        Assert.assertEquals(full, threads.get(2));
    }

    @Test
    public void testFindByUserIdPaginatedAnswerCountDesc() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserIdPaginatedAnswerCountDesc(user.getId(), 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.get(2));
        Assert.assertEquals(noCorrect, threads.get(1));
        Assert.assertEquals(full, threads.get(0));
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtAsc() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserIdPaginatedCreatedAtAsc(user.getId(), 1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.get(threads.size() - 1));
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtDesc() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserIdPaginatedCreatedAtDesc(user.getId(), 1, 10).getContent();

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
        final UserThread spam = JdbcTestUtils.Preexisting.Threads.SPAM;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedAnswerCountDesc(1, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
        Assert.assertTrue(threads.indexOf(noCorrect) < threads.indexOf(spam));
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
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        threadDao.hideThreadById(thread.getId());

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testUnhideThreadById() {
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.SPAM;

        threadDao.unhideThreadById(thread.getId());

        Assert.assertEquals(0,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testOpenThreadById() {
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.SPAM;

        threadDao.openThreadById(thread.getId());

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testReportUserThread() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final UserThreadReport report = threadDao.reportUserThread(user, thread,
                "I made such a good thread I'm reporting myself");

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(thread, report.getReportedThread());

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "thread_reports",
                        "thread_id = " + thread.getId() + " AND user_id = " + user.getId()));
    }

    @Test
    public void testGetThreadReportById() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.REMAINS;

        final Optional<UserThreadReport> maybeReport = threadDao.getThreadReportById(report.getId());

        Assert.assertTrue(maybeReport.isPresent());
        Assert.assertEquals(report, maybeReport.get());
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
        // Also testing timestamps sorting
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.REMAINS;

        final Pagination<UserThreadReport> reports = threadDao.getOpenThreadReportsPaginated(1, 10);

        Assert.assertEquals(2, reports.getTotal());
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
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.DESTROY;

        final Pagination<UserThreadReport> reports = threadDao.getRejectedThreadReportsPaginated(1, 10);

        Assert.assertEquals(3, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetThreadReportsToUserIdPaginated() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserThreadReport remains = JdbcTestUtils.Preexisting.Reports.Threads.REMAINS;
        final UserThreadReport real = JdbcTestUtils.Preexisting.Reports.Threads.REAL;

        final Pagination<UserThreadReport> reports = threadDao.getThreadReportsToUserIdPaginated(user.getId(), 1, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(remains, reports.getContent().getFirst());
        Assert.assertEquals(real, reports.getContent().getLast());
    }

    @Test
    public void testSetReportStatus() {
        final UserThreadReport report = JdbcTestUtils.Preexisting.Reports.Threads.TESTING;

        threadDao.setReportStatus(report, ReportStatus.APPROVED);

        final long count = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_reports",
                "id = " + report.getId() + " AND report_status = 2");

        Assert.assertEquals(1, count);
    }
}
