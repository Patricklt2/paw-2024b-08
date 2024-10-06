package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.*;

import org.junit.Assert;
import org.junit.Before;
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
public class UserAnswerJdbcDaoTest {
    @Autowired
    private UserAnswerJdbcDao answerDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreate() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "Everyone here is wrong, the answer is 42";

        UserAnswer answer = answerDao.create(user, thread, body, List.of());

        Assert.assertNotNull(answer);
        Assert.assertEquals(user.getId().longValue(), answer.getUser().getId().longValue());
        Assert.assertEquals(thread.getId(), answer.getThreadId());
        Assert.assertEquals(body, answer.getBody());
        Assert.assertTrue(answer.getAttachments().isEmpty());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answers",
                "user_id = " + user.getId() + " AND thread_id = " + thread.getId()));

        jdbcTemplate.query("SELECT * FROM answers WHERE id = ?",
                (rs, rn) -> {
                    Assert.assertNotNull(rs);
                    Assert.assertEquals(user.getId().longValue(), rs.getLong("user_id"));
                    Assert.assertEquals(thread.getId().longValue(), rs.getLong("thread_id"));
                    Assert.assertEquals(body, rs.getString("body"));
                    return null;
                }, answer.getId());
    }

    @Test
    public void testCreateNestedAnswer() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final String body = "Everyone here is wrong, the answer is 43";
        final UserAnswer parent = JdbcTestUtils.Preexisting.Answers.RIGHT;

        UserAnswer answer = answerDao.create(user, parent, body, List.of());

        Assert.assertNotNull(answer);
        Assert.assertEquals(user.getId().longValue(), answer.getUser().getId().longValue());
        Assert.assertEquals(parent.getThreadId(), answer.getThreadId());
        Assert.assertEquals(body, answer.getBody());
        Assert.assertTrue(answer.getAttachments().isEmpty());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answers",
                "user_id = " + user.getId() + " AND thread_id = " + parent.getThreadId()));

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_replies",
                "parent_id = " + parent.getId() + " AND reply_id = " + answer.getId()));
    }

    @Test
    public void testCreateWithAttachments() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "Everyone here is wrong, the answer is 44";
        final List<Image> attachments = List.of(JdbcTestUtils.Preexisting.Images.USED,
                JdbcTestUtils.Preexisting.Images.UNUSED);

        UserAnswer answer = answerDao.create(user, thread, body, attachments);

        Assert.assertNotNull(answer);
        Assert.assertEquals(attachments.stream().map(Image::getId).toList(), answer.getAttachments());

        Assert.assertEquals(2, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_attachments",
                "answer_id = " + answer.getId()));
    }

    @Test
    public void testCreateNestedAnswerWithAttachments() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "Everyone here is wrong, the answer is 45";
        final UserAnswer parent = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final List<Image> attachments = List.of(JdbcTestUtils.Preexisting.Images.USED,
                JdbcTestUtils.Preexisting.Images.UNUSED);

        UserAnswer answer = answerDao.create(user, parent, body, attachments);

        Assert.assertNotNull(answer);
        Assert.assertEquals(attachments.stream().map(Image::getId).toList(), answer.getAttachments());

        Assert.assertEquals(2, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_attachments",
                "answer_id = " + answer.getId()));
    }

    @Ignore("This used to be true, but not anymore")
    @Test(expected = InvalidEntryException.class)
    public void testCreateDuplicated() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "I'm such a spammy bot I will try to reply twice";

        answerDao.create(user, thread, body, List.of());
    }

    @Test
    public void testFindById() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final Optional<UserAnswer> maybeAnswer = answerDao.findById(answer.getId());

        Assert.assertTrue(maybeAnswer.isPresent());
        Assert.assertEquals(answer, maybeAnswer.get());
        Assert.assertArrayEquals(answer.getAttachments().toArray(), maybeAnswer.get().getAttachments().toArray());
    }

    @Test
    public void testFindByThreadIdPaginated() {
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final UserAnswer answer1 = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final UserAnswer answer2 = JdbcTestUtils.Preexisting.Answers.WRONG;

        final int pageSize = 10;
        final int pageNum = 1;

        final Pagination<UserAnswer> answers = answerDao.findByThreadIdPaginated(thread.getId(), pageNum, pageSize);

        Assert.assertEquals(2, answers.getContent().size());
        Assert.assertTrue(answers.getContent().contains(answer1));
        Assert.assertTrue(answers.getContent().contains(answer2));
    }

    @Test
    public void testGetAnswerReportById() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.REAL;

        final Optional<UserAnswerReport> maybeReport = answerDao.getAnswerReportById(report.getId());

        Assert.assertTrue(maybeReport.isPresent());
        Assert.assertEquals(report, maybeReport.get());
    }

    @Test
    public void testGetAnswerReportByIdThatHasRepliesAndWontMakeMeCryTooMuch() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.CHAOS;

        final Optional<UserAnswerReport> maybeReport = answerDao.getAnswerReportById(report.getId());

        Assert.assertTrue(maybeReport.isPresent());
        Assert.assertEquals(report, maybeReport.get());
    }

    @Test
    public void testGetAnswerReports() {
        final UserAnswerReport report1 = JdbcTestUtils.Preexisting.Reports.Answers.REAL;
        final UserAnswerReport report2 = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;
        final UserAnswerReport report3 = JdbcTestUtils.Preexisting.Reports.Answers.CHAOS;

        final Pagination<UserAnswerReport> reports = answerDao.getAnswerReports(1, 10);

        Assert.assertEquals(3, reports.getTotal());

        final Optional<UserAnswerReport> maybeReport1 = reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report1.getId())).findFirst();
        final Optional<UserAnswerReport> maybeReport2 = reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report2.getId())).findFirst();
        final Optional<UserAnswerReport> maybeReport3 = reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report3.getId())).findFirst();

        Assert.assertEquals(report1, maybeReport1.get());
        Assert.assertEquals(report2, maybeReport2.get());
        Assert.assertEquals(report3, maybeReport3.get());
    }

    @Test
    public void testGetAnswerReportsToUserIdPaginated() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswerReport report1 = JdbcTestUtils.Preexisting.Reports.Answers.REAL;
        final UserAnswerReport report2 = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        final Pagination<UserAnswerReport> reports = answerDao.getAnswerReportsToUserIdPaginated(user.getId(), 1, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report1));
        Assert.assertTrue(reports.getContent().contains(report2));
    }

    @Test
    public void testHasReplied() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final boolean hasReplied = answerDao.hasReplied(thread.getId(), user.getId());

        Assert.assertTrue(hasReplied);
    }

    @Test
    public void testHasNotReplied() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final boolean hasReplied = answerDao.hasReplied(thread.getId(), user.getId());

        Assert.assertFalse(hasReplied);
    }

    @Test
    public void testHasVoted() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final boolean hasVoted = answerDao.hasVoted(answer.getId(), user.getId());

        Assert.assertTrue(hasVoted);
    }

    @Test
    public void testHasNotVoted() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final boolean hasVoted = answerDao.hasVoted(answer.getId(), user.getId());

        Assert.assertFalse(hasVoted);
    }

    @Test
    public void testGetUpvotedAnswersIds() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final List<Long> upvoted = answerDao.getUpvotedAnswersIds(user.getId(), thread.getId());

        Assert.assertEquals(1, upvoted.size());
        Assert.assertEquals(answer.getId(), upvoted.get(0));
    }

    @Test
    public void testUpVote() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.upVote(user.getId(), answer.getId());

        final int votes = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_upvotes",
                "answer_id = " + answer.getId());
        final int botti_votes = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_upvotes",
                "user_id = " + user.getId());

        Assert.assertEquals(3, votes);
        Assert.assertEquals(1, botti_votes);
    }

    @Test(expected = InvalidEntryException.class)
    public void testUpVoteTwice() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.upVote(user.getId(), answer.getId());
    }

    @Test
    public void testRemoveVote() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.removeVote(user.getId(), answer.getId());

        final int votes = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_upvotes",
                "answer_id = " + answer.getId());
        final int bot_votes = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_upvotes",
                "user_id = " + user.getId());

        Assert.assertEquals(1, votes);
        Assert.assertEquals(0, bot_votes);
    }

    @Test
    public void testReportUserAnswer() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.BOT_ROLELESS;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final String reason = "This answer is too right";

        final UserAnswerReport report = answerDao.reportUserAnswer(user, answer, reason);

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(answer, report.getReportedAnswer());
        Assert.assertEquals(reason, report.getReportReason());

        final long count = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_reports",
                "user_id = " + user.getId() + " AND answer_id = " + answer.getId());

        Assert.assertEquals(1, count);
    }

    @Test
    public void testSetReportStatus() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        answerDao.setReportStatus(report, ReportStatus.APPROVED);

        final long count = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_reports",
                "id = " + report.getId() + " AND report_status = 2");

        Assert.assertEquals(1, count);
    }

    @Test
    public void testFindByThreadIdPaginatedCreatedAtAsc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final List<UserAnswer> answers = answerDao.findByThreadIdPaginatedCreatedAtAsc(answer.getThreadId(), 1,
                10).getContent();
        final UserAnswer lastAnswer = answers.get(answers.size() - 1);

        Assert.assertNotNull(answers);
        Assert.assertEquals(answer, lastAnswer);
    }

    @Test
    public void testFindByThreadIdPaginatedCreatedAtDesc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final Optional<UserAnswer> maybeAnswer = answerDao.findByThreadIdPaginatedCreatedAtDesc(answer.getThreadId(), 1,
                10).getContent().stream().findFirst();

        Assert.assertTrue(maybeAnswer.isPresent());
        Assert.assertEquals(answer, maybeAnswer.get());
    }

    @Test
    public void testFindByThreadIdPaginatedVotesAsc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final List<UserAnswer> answers = answerDao.findByThreadIdPaginatedVotesAsc(answer.getThreadId(), 1,
                10).getContent();
        final UserAnswer lastAnswer = answers.get(answers.size() - 1);

        Assert.assertNotNull(answers);
        Assert.assertEquals(answer, lastAnswer);
    }

    @Test
    public void testFindByThreadIdPaginatedVotesDesc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final Optional<UserAnswer> maybeAnswer = answerDao.findByThreadIdPaginatedVotesDesc(answer.getThreadId(), 1,
                10).getContent().stream().findFirst();

        Assert.assertTrue(maybeAnswer.isPresent());
        Assert.assertEquals(answer, maybeAnswer.get());
    }

    @Test
    public void testHideAnswerById() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.hideAnswerById(answer.getId());

        final int hidden = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_hidden",
                "answer_id = " + answer.getId());

        Assert.assertEquals(1, hidden);
    }

    @Test(expected = InvalidEntryException.class)
    public void testHideHiddenAnswerById() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.OFFTOPIC;

        answerDao.hideAnswerById(answer.getId());
    }

    @Test
    public void testUnhideAnswerById() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.OFFTOPIC;

        answerDao.unhideAnswerById(answer.getId());

        final int hidden = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_hidden",
                "answer_id = " + answer.getId());

        Assert.assertEquals(0, hidden);
    }

    @Test
    public void testUnhideVisibleAnswerById() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.unhideAnswerById(answer.getId());

        final int hidden = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_hidden",
                "answer_id = " + answer.getId());

        Assert.assertEquals(0, hidden);
    }

    @Test
    public void testGetAllAnswerReportsPaginated() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.REAL;

        final Pagination<UserAnswerReport> reports = answerDao.getAllAnswerReportsPaginated(1, 10);

        Assert.assertEquals(3, reports.getTotal());
        Assert.assertTrue(reports.getContent().contains(report));
    }

    @Test
    public void testGetApprovedAnswerReportsPaginated() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.REAL;

        final Pagination<UserAnswerReport> reports = answerDao.getApprovedAnswerReportsPaginated(1, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetOpenAnswerReportsPaginated() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        final Pagination<UserAnswerReport> reports = answerDao.getOpenAnswerReportsPaginated(1, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testGetRejectedAnswerReportsPaginated() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.CHAOS;

        final Pagination<UserAnswerReport> reports = answerDao.getRejectedAnswerReportsPaginated(1, 10);

        Assert.assertEquals(1, reports.getTotal());
        Assert.assertEquals(report, reports.getContent().getFirst());
    }

    @Test
    public void testFindByAnswerIdPaginated() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final UserAnswer reply = JdbcTestUtils.Preexisting.Answers.INCEPTION;

        final Pagination<UserAnswer> replies = answerDao.findByAnswerIdPaginated(answer.getId(), 1, 10);

        Assert.assertEquals(1, replies.getTotal());
        Assert.assertEquals(reply, replies.getContent().getFirst());
    }
}
