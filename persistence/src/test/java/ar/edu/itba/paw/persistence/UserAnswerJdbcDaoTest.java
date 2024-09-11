package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.*;
import org.junit.Assert;
import org.junit.Before;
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
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:tags.sql")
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
    public void testCreateWithAttachments() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final String body = "Everyone here is wrong, the answer is 43";
        final List<Image> attachments = List.of(JdbcTestUtils.Preexisting.Images.USED,
                JdbcTestUtils.Preexisting.Images.UNUSED);

        UserAnswer answer = answerDao.create(user, thread, body, attachments);

        Assert.assertNotNull(answer);
        Assert.assertEquals(attachments.stream().map(Image::getId).toList(), answer.getAttachments());

        Assert.assertEquals(2, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "answer_attachments",
                "answer_id = " + answer.getId()));
    }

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
    @Deprecated
    public void testFindByThreadId() {
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final UserAnswer answer1 = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final UserAnswer answer2 = JdbcTestUtils.Preexisting.Answers.WRONG;

        final List<UserAnswer> answers = answerDao.findByThreadId(thread.getId());

        Assert.assertEquals(2, answers.size());
        Assert.assertTrue(answers.contains(answer1));
        Assert.assertTrue(answers.contains(answer2));
    }

    @Test
    public void testFindByThreadIdPaginated() {
        final UserThread thread = JdbcTestUtils.Preexisting.Threads.FULL;
        final UserAnswer answer1 = JdbcTestUtils.Preexisting.Answers.RIGHT;
        final UserAnswer answer2 = JdbcTestUtils.Preexisting.Answers.WRONG;

        final int pageSize = 10;
        final int pageNum = 1;

        final Pagination<UserAnswer> answers = answerDao.findByThreadIdPaginated(thread.getId(),pageNum,pageSize);

        Assert.assertEquals(2, answers.getContent().size());
        Assert.assertTrue(answers.getContent().contains(answer1));
        Assert.assertTrue(answers.getContent().contains(answer2));
    }
}
