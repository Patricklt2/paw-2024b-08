package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
public class UserThreadJdbcDaoTest {
    private static final Image PREEXISTING_IMAGE = new Image(1, "I".getBytes());
    private static final Tag PREEXISTING_TAG = new Tag(1, "tag1");

    private static final User PREEXISTING_USER = new User(1, "user@itba.edu.ar");
    private static final User PREEXISTING_USER_BOT = new User(2, "bot@itba.edu.ar");

    private static final UserThread PREEXISTING_THREAD_SIMPLE = new UserThread(1, PREEXISTING_USER.getId(), "No answer",
            "Body", new Timestamp(0), null);

    private static final UserThread PREEXISTING_THREAD_NO_CORRECT = new UserThread(2, PREEXISTING_USER.getId(),
            "1 answer", "Body", new Timestamp(0), null);

    private static final UserThread PREEXISTING_THREAD_FULL = new UserThread(3, PREEXISTING_USER.getId(),
            "2 answers and 1 correct", "Body with images and tags", new Timestamp(0), 3L);

    private static final UserAnswer PREEXISTING_ANSWER_OFFTOPIC = new UserAnswer(1, PREEXISTING_USER_BOT.getId(),
            PREEXISTING_THREAD_NO_CORRECT.getId(), "Off topic", new Timestamp(0));

    private static final UserAnswer PREEXISTING_ANSWER_WRONG = new UserAnswer(2, PREEXISTING_USER_BOT.getId(),
            PREEXISTING_THREAD_FULL.getId(), "Wrong", new Timestamp(0));

    private static final UserAnswer PREEXISTING_ANSWER_RIGHT = new UserAnswer(3, PREEXISTING_USER.getId(),
            PREEXISTING_THREAD_FULL.getId(), "Correct and with images", new Timestamp(0));

    private final String NEW_TITLE = "title";
    private final String NEW_BODY = "body";

    @Autowired
    private UserThreadJdbcDao threadDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @BeforeClass
    public static void setupClass() {
        PREEXISTING_THREAD_SIMPLE.setTags(List.of());
        PREEXISTING_THREAD_SIMPLE.setAttachments(List.of());

        PREEXISTING_THREAD_NO_CORRECT.setTags(List.of());
        PREEXISTING_THREAD_NO_CORRECT.setAttachments(List.of());

        PREEXISTING_THREAD_FULL.setTags(List.of(PREEXISTING_TAG));
        PREEXISTING_THREAD_FULL.setAttachments(List.of(PREEXISTING_IMAGE.getId()));

        PREEXISTING_ANSWER_RIGHT.setAttachments(List.of(PREEXISTING_IMAGE.getId()));
    }

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreateSimple() throws SQLException {
        UserThread thread = threadDao.create(PREEXISTING_USER, NEW_TITLE, NEW_BODY, List.of(),
                List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(PREEXISTING_USER.getId().longValue(), thread.getUserId());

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
        UserThread thread = threadDao.create(PREEXISTING_USER, NEW_TITLE, NEW_BODY, List.of(PREEXISTING_TAG),
                List.of());

        Assert.assertNotNull(thread);
        Assert.assertEquals(PREEXISTING_USER.getId().longValue(), thread.getUserId());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertEquals(1, thread.getTags().size());
        Assert.assertEquals(PREEXISTING_TAG.getId(), thread.getTags().get(0).getId());

        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateAttachments() throws SQLException {
        UserThread thread = threadDao.create(PREEXISTING_USER, NEW_TITLE, NEW_BODY, List.of(),
                List.of(PREEXISTING_IMAGE));

        Assert.assertNotNull(thread);
        Assert.assertEquals(PREEXISTING_USER.getId().longValue(), thread.getUserId());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertTrue(thread.getTags().isEmpty());

        Assert.assertEquals(1, thread.getAttachments().size());
        Assert.assertEquals(PREEXISTING_IMAGE.getId(), thread.getAttachments().get(0));
    }

    @Test
    public void testCreateFull() throws SQLException {
        UserThread thread = threadDao.create(PREEXISTING_USER, NEW_TITLE, NEW_BODY, List.of(PREEXISTING_TAG),
                List.of(PREEXISTING_IMAGE));

        Assert.assertNotNull(thread);
        Assert.assertEquals(PREEXISTING_USER.getId().longValue(), thread.getUserId());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertEquals(1, thread.getTags().size());
        Assert.assertEquals(PREEXISTING_TAG.getId(), thread.getTags().get(0).getId());

        Assert.assertEquals(1, thread.getAttachments().size());
        Assert.assertEquals(PREEXISTING_IMAGE.getId(), thread.getAttachments().get(0));
    }

    @Test
    public void testFindById() {
        Optional<UserThread> maybeThread = threadDao.findById(PREEXISTING_THREAD_SIMPLE.getId());

        Assert.assertTrue(maybeThread.isPresent());
        Assert.assertEquals(PREEXISTING_THREAD_SIMPLE.getId(), maybeThread.get().getId());
    }

    @Test
    public void testFindByUserIdUser() {
        List<UserThread> threads = threadDao.findByUserId(PREEXISTING_USER.getId());

        Assert.assertEquals(3, threads.size());

        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), PREEXISTING_THREAD_SIMPLE.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), PREEXISTING_THREAD_NO_CORRECT.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), PREEXISTING_THREAD_FULL.getId())));
    }

    @Test
    public void testFindByUserIdBot() {
        List<UserThread> threads = threadDao.findByUserId(PREEXISTING_USER_BOT.getId());

        Assert.assertEquals(0, threads.size());
    }

    @Test
    public void testMarkCorrect() {
        // The irony
        threadDao.markCorrect(PREEXISTING_THREAD_NO_CORRECT, PREEXISTING_ANSWER_OFFTOPIC);

        Long correct = jdbcTemplate.query("SELECT correct FROM threads WHERE id = ?", (rs, rowNum) -> {
            return rs.getLong("correct");
        }, PREEXISTING_THREAD_NO_CORRECT.getId()).getFirst();

        Assert.assertNotNull(correct);
        Assert.assertEquals(PREEXISTING_ANSWER_OFFTOPIC.getId(), correct);
    }
}
