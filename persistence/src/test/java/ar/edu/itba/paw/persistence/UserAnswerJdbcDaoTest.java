package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.*;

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

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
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
@Sql(scripts = "classpath:upvotes.sql")
public class UserAnswerJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserAnswerJdbcDao answerDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreate() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "Everyone here is wrong, the answer is 42";

        UserAnswer answer = answerDao.create(user, thread, body, List.of());

        Assert.assertNotNull(answer);
        Assert.assertEquals(user, answer.getUser());
        Assert.assertEquals(thread, answer.getThread());
        Assert.assertEquals(body, answer.getBody());
        Assert.assertTrue(answer.getAttachments().isEmpty());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "answers",
                "user_id = " + user.getId() + " AND thread_id = " + thread.getId()));
    }

    @Test
    public void testCreateNestedAnswer() {
        final User user = em.find(User.class, JdbcTestUtils.Preexisting.Users.BOTTI.getId());
        final String body = "Everyone here is wrong, the answer is 43";
        final UserAnswer parent = em.find(UserAnswer.class, JdbcTestUtils.Preexisting.Answers.RIGHT.getId());

        UserAnswer answer = answerDao.create(user, parent, body, List.of());

        Assert.assertNotNull(answer);
        Assert.assertEquals(user, answer.getUser());
        Assert.assertEquals(parent, answer.getParent());
        Assert.assertEquals(body, answer.getBody());
        Assert.assertTrue(answer.getAttachments().isEmpty());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "answers",
                "user_id = " + user.getId() + " AND thread_id = " + parent.getThread().getId()));

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "answer_replies",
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
        Assert.assertEquals(attachments.stream().map(Image::getId).collect(Collectors.toSet()),
                answer.getAttachments());

        Assert.assertEquals(2, JdbcTestUtils.countRowsInTableWhere(em, "answer_attachments",
                "answer_id = " + answer.getId()));
    }

    @Test
    public void testCreateNestedAnswerWithAttachments() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final String body = "Everyone here is wrong, the answer is 45";
        final UserAnswer parent = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final List<Image> attachments = List.of(JdbcTestUtils.Preexisting.Images.USED,
                JdbcTestUtils.Preexisting.Images.UNUSED);

        UserAnswer answer = answerDao.create(user, parent, body, attachments);

        Assert.assertNotNull(answer);
        Assert.assertEquals(attachments.stream().map(Image::getId).collect(
                Collectors.toSet()), answer.getAttachments());

        Assert.assertEquals(2, JdbcTestUtils.countRowsInTableWhere(em, "answer_attachments",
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

        final UserAnswer maybeAnswer = answerDao.find(answer.getId());

        Assert.assertNotNull(maybeAnswer);
        Assert.assertEquals(answer, maybeAnswer);
        Assert.assertArrayEquals(answer.getAttachments().toArray(), maybeAnswer.getAttachments().toArray());
    }

    @Test
    public void testGetAnswerReportById() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.REAL;

        final UserAnswerReport maybeReport = answerDao.findAnswerReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAnswerReportByIdThatHasRepliesAndWontMakeMeCryTooMuch() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.CHAOS;

        final UserAnswerReport maybeReport = answerDao.findAnswerReport(report.getId());

        Assert.assertNotNull(maybeReport);
        Assert.assertEquals(report, maybeReport);
    }

    @Test
    public void testGetAnswerReportsToUserIdPaginated() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswerReport report1 = JdbcTestUtils.Preexisting.Reports.Answers.REAL;
        final UserAnswerReport report2 = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        final Pagination<UserAnswerReport> reports = answerDao.getAnswerReportsToUserPaginated(user, 1, 10);

        Assert.assertEquals(2, reports.getTotal());
        Assert.assertEquals(report1, reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report1.getId())).findFirst().orElse(null));
        Assert.assertEquals(report2, reports.getContent().stream()
                .filter(e -> Objects.equals(e.getId(), report2.getId())).findFirst().orElse(null));
    }

    @Test
    public void testHasReplied() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final boolean hasReplied = answerDao.hasReplied(user, thread);

        Assert.assertTrue(hasReplied);
    }

    @Test
    public void testHasNotReplied() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;

        final boolean hasReplied = answerDao.hasReplied(user, thread);

        Assert.assertFalse(hasReplied);
    }

    @Test
    public void testHasVoted() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final boolean hasVoted = answerDao.hasVoted(user, answer);

        Assert.assertTrue(hasVoted);
    }

    @Test
    public void testHasNotVoted() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.WRONG;

        final boolean hasVoted = answerDao.hasVoted(user, answer);

        Assert.assertFalse(hasVoted);
    }

    @Test
    public void testGetUpvotedAnswersIds() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final List<Long> upvoted = answerDao.getUpvotedAnswersIds(user, thread);

        Assert.assertEquals(1, upvoted.size());
        Assert.assertEquals(answer.getId(), upvoted.get(0));
    }

    @Test
    public void testUpVote() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.upvote(user, answer);

        final int votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes", "answer_id = " + answer.getId());
        final int botti_votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes", "user_id = " + user.getId());

        Assert.assertEquals(3, votes);
        Assert.assertEquals(3, botti_votes);
    }

    @Test
    public void testUpVoteTwice() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final int before_votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes",
                "answer_id = " + answer.getId());

        answerDao.upvote(user, answer);

        final int after_votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes",
                "answer_id = " + answer.getId());

        Assert.assertEquals(before_votes, after_votes);
    }

    @Test
    public void testRemoveVote() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        answerDao.removeVote(user, answer);

        final int votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes", "answer_id = " + answer.getId());
        final int bot_votes = JdbcTestUtils.countRowsInTableWhere(em, "answer_upvotes", "user_id = " + user.getId());

        Assert.assertEquals(2, votes);
        Assert.assertEquals(0, bot_votes);
    }

    @Test
    public void testReportUserAnswer() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final String reason = "This answer is too right";

        final UserAnswerReport report = answerDao.reportUserAnswer(user, answer, reason);

        Assert.assertNotNull(report);
        Assert.assertEquals(user, report.getUser());
        Assert.assertEquals(answer, report.getReportedAnswer());
        Assert.assertEquals(reason, report.getReportReason());

        final long count = JdbcTestUtils.countRowsInTableWhere(em, "answer_reports",
                "user_id = " + user.getId() + " AND answer_id = " + answer.getId());

        Assert.assertEquals(1, count);
    }

    @Test
    public void testSetReportStatus() {
        final UserAnswerReport report = JdbcTestUtils.Preexisting.Reports.Answers.PENDING_REAL;

        answerDao.setReportStatus(report, ReportStatus.Type.APPROVED.get());

        final long count = JdbcTestUtils.countRowsInTableWhere(em, "answer_reports",
                "id = " + report.getId() + " AND report_status = 2");

        Assert.assertEquals(1, count);
    }

    @Test
    public void testFindByThreadIdPaginatedCreatedAtAsc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final UserAnswer lastAnswer = answerDao.findByThreadPaginatedCreatedAtAsc(answer.getThread(), 1,
                10).getContent().getLast();

        Assert.assertNotNull(lastAnswer);
        Assert.assertEquals(answer, lastAnswer);
    }

    @Test
    public void testFindByThreadIdPaginatedCreatedAtDesc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final UserAnswer maybeAnswer = answerDao.findByThreadPaginatedCreatedAtDesc(answer.getThread(), 1,
                10).getContent().getFirst();

        Assert.assertNotNull(maybeAnswer);
        Assert.assertEquals(answer, maybeAnswer);
    }

    @Test
    public void testFindByThreadIdPaginatedVotesAsc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final UserAnswer lastAnswer = answerDao.findByThreadPaginatedVotesAsc(answer.getThread(), 1,
                10).getContent().getLast();

        Assert.assertNotNull(lastAnswer);
        Assert.assertEquals(answer, lastAnswer);
    }

    @Test
    public void testFindByThreadIdPaginatedVotesDesc() {
        final UserAnswer answer = JdbcTestUtils.Preexisting.Answers.RIGHT;

        final UserAnswer maybeAnswer = answerDao.findByThreadPaginatedVotesDesc(answer.getThread(), 1,
                10).getContent().getFirst();

        Assert.assertNotNull(maybeAnswer);
        Assert.assertEquals(answer, maybeAnswer);
    }

    @Test
    public void testHideAnswerById() {
        final UserAnswer answer = em.find(UserAnswer.class, JdbcTestUtils.Preexisting.Answers.RIGHT.getId());

        answerDao.hideAnswer(answer);

        final int hidden = JdbcTestUtils.countRowsInTableWhere(em, "answer_hidden", "answer_id = " + answer.getId());

        Assert.assertEquals(1, hidden);
    }

    @Test(expected = InvalidEntryException.class)
    public void testHideHiddenAnswerById() {
        final UserAnswer answer = em.find(UserAnswer.class, JdbcTestUtils.Preexisting.Answers.OFFTOPIC.getId());

        answerDao.hideAnswer(answer);
    }

    @Test
    public void testUnhideAnswerById() {
        final UserAnswer answer = em.find(UserAnswer.class, JdbcTestUtils.Preexisting.Answers.OFFTOPIC.getId());

        answerDao.unhideAnswer(answer);

        final int hidden = JdbcTestUtils.countRowsInTableWhere(em, "answer_hidden", "answer_id = " + answer.getId());

        Assert.assertEquals(0, hidden);
    }

    @Test(expected = InvalidEntryException.class)
    public void testUnhideVisibleAnswerById() {
        final UserAnswer answer = em.find(UserAnswer.class, JdbcTestUtils.Preexisting.Answers.RIGHT.getId());

        answerDao.unhideAnswer(answer);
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

        final Pagination<UserAnswer> replies = answerDao.findByAnswerPaginated(answer, 1, 10);

        Assert.assertEquals(1, replies.getTotal());
        Assert.assertEquals(reply, replies.getContent().getFirst());
    }
}
