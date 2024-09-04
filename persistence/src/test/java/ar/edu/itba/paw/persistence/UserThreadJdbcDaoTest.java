package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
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
import ar.edu.itba.paw.models.UserWithoutRoles;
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
    public void testCount() {
        Assert.assertEquals(3, threadDao.count());
    }

    @Test
    public void testGet() {
        List<UserThread> threads = threadDao.get(1, 10);

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(JdbcTestUtils.Preexisting.Threads.FULL, threads.getFirst());
    }

    @Test
    public void testGetSmoll() {
        List<UserThread> threads = threadDao.get(1, 1);

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(JdbcTestUtils.Preexisting.Threads.FULL, threads.getFirst());
    }

    @Test
    public void testFindById() {
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        Optional<UserThread> maybeThread = threadDao.findById(full.getId());

        Assert.assertTrue(maybeThread.isPresent());
        Assert.assertEquals(full.getId(), maybeThread.get().getId());
        Assert.assertArrayEquals(full.getTags().stream().map(Tag::getId).toArray(),
                maybeThread.get().getTags().stream().map(Tag::getId).toArray());
        Assert.assertArrayEquals(full.getAttachments().toArray(),
                maybeThread.get().getAttachments().toArray());
    }

    @Test
    public void testFindByUserIdUser() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JdbcTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.findByUserId(user.getId());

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
    public void testFindByUserIdBot() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.BOT;

        List<UserThread> threads = threadDao.findByUserId(user.getId());

        Assert.assertEquals(0, threads.size());
    }

    @Test
    public void testFindByTagsIds() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JdbcTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.findByTagsIds(List.of(tag.getId()));

        Assert.assertEquals(2, threads.size());
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), noCorrect.getId())));
        Assert.assertTrue(
                threads.stream().anyMatch(t -> Objects.equals(t.getId(), full.getId())));
    }

    @Test
    public void testFindBy2TagsIds() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;
        final UserThread full = JdbcTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.findByTagsIds(List.of(tag.getId(), tag2.getId()));

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(full.getId(), threads.stream().findFirst().get().getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFindByNoTagsIds() {
        threadDao.findByTagsIds(List.of());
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
}
