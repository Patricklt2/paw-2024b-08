package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import org.junit.Assert;
import org.junit.Before;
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
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
public class UserThreadJpaDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserThreadJpaDao threadDao;

    private final String NEW_TITLE = "title";
    private final String NEW_BODY = "body";

    @Before
    public void setup() {
        em.clear();
        JpaTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreateSimple() throws SQLException {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(), List.of(), null);

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());

        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());

        Assert.assertTrue(thread.getTags().isEmpty());
        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateTags() throws SQLException {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of(), null);

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertEquals(Set.of(tag), thread.getTags());
        Assert.assertTrue(thread.getAttachments().isEmpty());
    }

    @Test
    public void testCreateAttachments() throws SQLException {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final Image img = JpaTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(),
                List.of(img), null);

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertTrue(thread.getTags().isEmpty());
        Assert.assertEquals(Set.of(img.getId()), thread.getAttachments());
    }

    @Test
    public void testCreateFull() throws SQLException {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;
        final Image img = JpaTestUtils.Preexisting.Images.USED;

        UserThread thread = threadDao.create(user, NEW_TITLE, NEW_BODY, List.of(tag), List.of(img), null);

        Assert.assertNotNull(thread);
        Assert.assertEquals(user, thread.getUser());
        Assert.assertEquals(NEW_TITLE, thread.getTitle());
        Assert.assertEquals(NEW_BODY, thread.getBody());
        Assert.assertEquals(Set.of(tag), thread.getTags());
        Assert.assertEquals(Set.of(img.getId()), thread.getAttachments());
    }

    @Test
    public void testMarkCorrect() {
        final UserThread incorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserAnswer offtopic = JpaTestUtils.Preexisting.Answers.OFFTOPIC;

        // The irony
        threadDao.markCorrect(incorrect, offtopic);

        Assert.assertEquals(1, JpaTestUtils.countRowsInTableWhere(em, "threads",
                "id = " + incorrect.getId() + " AND correct = " + offtopic.getId()));
    }

    @Test
    public void testFindById() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        UserThread maybeThread = threadDao.find(full.getId());

        Assert.assertNotNull(maybeThread);
        Assert.assertEquals(full, maybeThread);
    }

    @Test
    public void testDeleteByThreadId() {
        final UserThread full = em.find(UserThread.class, JpaTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.delete(full);

        Assert.assertEquals(1, JpaTestUtils.countRowsInTableWhere(em, "threads_view",
                "id = " + full.getId() + " AND is_hidden = true"));
    }

    @Test
    public void testFindByTagsIdsPaginatedAnswerCountAsc() {
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByTagsIdsPaginatedAnswerCountAsc(List.of(tag.getId()), 0, 10).getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertEquals(noCorrect, threads.getFirst());
        Assert.assertEquals(full, threads.getLast());
    }

    @Test
    public void testFindByTagsIdsPaginatedAnswerCountDesc() {
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByTagsIdsPaginatedAnswerCountDesc(List.of(tag.getId()), 0, 10).getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertEquals(full, threads.getFirst());
        Assert.assertEquals(noCorrect, threads.getLast());
    }

    @Test
    public void testFindByTagsIdsPaginatedCreatedAtAsc() {
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByTagsIdsPaginatedCreatedAtAsc(List.of(tag.getId()), 0, 10).getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertEquals(noCorrect, threads.getFirst());
        Assert.assertEquals(full, threads.getLast());
    }

    @Test
    public void testFindByTagsIdsPaginatedCreatedAtDesc() {
        final Tag tag = JpaTestUtils.Preexisting.Tags.TAG;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByTagsIdsPaginatedCreatedAtDesc(List.of(tag.getId()), 0, 10).getContent();

        Assert.assertEquals(2, threads.size());
        Assert.assertEquals(full, threads.getFirst());
        Assert.assertEquals(noCorrect, threads.getLast());
    }

    @Test
    public void testFindByUserIdPaginatedAnswerCountAsc() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserThread simple = JpaTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedAnswerCountAsc(user, 0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.get(0));
        Assert.assertEquals(noCorrect, threads.get(1));
        Assert.assertEquals(full, threads.get(2));
    }

    @Test
    public void testFindByUserIdPaginatedAnswerCountDesc() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedAnswerCountDesc(user, 0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtAsc() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedCreatedAtAsc(user, 0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getLast());
    }

    @Test
    public void testFindByUserIdPaginatedCreatedAtDesc() {
        final User user = JpaTestUtils.Preexisting.Users.HUMAN;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao
                .findByUserPaginatedCreatedAtDesc(user, 0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetPaginatedAnswerCountAsc() {
        final UserThread spam = JpaTestUtils.Preexisting.Threads.SPAM;
        final UserThread simple = JpaTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread noCorrect = JpaTestUtils.Preexisting.Threads.NO_CORRECT;

        List<UserThread> threads = threadDao.getPaginatedAnswerCountAsc(0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(simple, threads.getFirst());
        Assert.assertTrue(threads.indexOf(noCorrect) > threads.indexOf(spam));
    }

    @Test
    public void testGetPaginatedAnswerCountDesc() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedAnswerCountDesc(0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetPaginatedCreatedAtAsc() {
        final UserThread simple = JpaTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedCreatedAtAsc(0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertTrue(threads.indexOf(full) > threads.indexOf(simple));
    }

    @Test
    public void testGetPaginatedCreatedAtDesc() {
        final UserThread simple = JpaTestUtils.Preexisting.Threads.SIMPLE;
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;

        List<UserThread> threads = threadDao.getPaginatedCreatedAtDesc(0, 10).getContent();

        Assert.assertEquals(3, threads.size());
        Assert.assertTrue(threads.indexOf(full) < threads.indexOf(simple));
    }

    @Test
    public void testHideThreadById() {
        final UserThread thread = em.find(UserThread.class, JpaTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.hide(thread);

        Assert.assertEquals(1,
                JpaTestUtils.countRowsInTableWhere(em, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testUnhideThreadById() {
        final UserThread thread = em.find(UserThread.class, JpaTestUtils.Preexisting.Threads.SPAM.getId());

        threadDao.unhide(thread);

        Assert.assertEquals(0,
                JpaTestUtils.countRowsInTableWhere(em, "thread_hidden", "thread_id = " + thread.getId()));
    }

    @Test
    public void testCloseThreadById() {
        final UserThread open = em.find(UserThread.class, JpaTestUtils.Preexisting.Threads.FULL.getId());

        threadDao.close(open);

        Assert.assertEquals(1,
                JpaTestUtils.countRowsInTableWhere(em, "thread_closed", "thread_id = " + open.getId()));
    }

    @Test(expected = InvalidEntryException.class)
    public void testOpenThreadById() {
        final UserThread thread = em.find(UserThread.class, JpaTestUtils.Preexisting.Threads.SPAM.getId());

        threadDao.open(thread);
    }

    @Test
    public void testGetByCommunityPaginatedCreatedAtAsc() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;
        final Community community = JpaTestUtils.Preexisting.Communities.TERMINIDS;

        List<UserThread> threads = threadDao.getByCommunityPaginatedCreatedAtAsc(0, 10, community).getContent();

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetByCommunityPaginatedCreatedAtDesc() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;
        final Community community = JpaTestUtils.Preexisting.Communities.TERMINIDS;

        List<UserThread> threads = threadDao.getByCommunityPaginatedCreatedAtDesc(0, 10, community).getContent();

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetByCommunityPaginatedAnswerCountAsc() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;
        final Community community = JpaTestUtils.Preexisting.Communities.TERMINIDS;

        List<UserThread> threads = threadDao.getByCommunityPaginatedAnswerCountAsc(0, 10, community).getContent();

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }

    @Test
    public void testGetByCommunityPaginatedAnswerCountDesc() {
        final UserThread full = JpaTestUtils.Preexisting.Threads.FULL;
        final Community community = JpaTestUtils.Preexisting.Communities.TERMINIDS;

        List<UserThread> threads = threadDao.getByCommunityPaginatedAnswerCountDesc(0, 10, community).getContent();

        Assert.assertEquals(1, threads.size());
        Assert.assertEquals(full, threads.getFirst());
    }
}
