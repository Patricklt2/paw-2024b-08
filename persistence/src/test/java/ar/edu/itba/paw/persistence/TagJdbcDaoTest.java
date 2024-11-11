package ar.edu.itba.paw.persistence;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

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

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:threads.sql")
public class TagJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private TagJdbcDao tagDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testGetAll() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;

        List<Tag> tags = tagDao.getAll();

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(em, "tags"), tags.size());
        Assert.assertTrue(tags.contains(tag));
        Assert.assertTrue(tags.contains(tag2));
    }

    @Test
    public void testFindById() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        Tag maybeTag = tagDao.find(tag.getId());

        Assert.assertNotNull(maybeTag);
        Assert.assertEquals(tag, maybeTag);
    }

    @Test
    public void testFindByIdFake() {
        Tag maybeTag = tagDao.find(0);

        Assert.assertNull(maybeTag);
    }

    @Test
    public void testFindByName() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        Tag maybeTag = tagDao.findByName(tag.getTag());

        Assert.assertNotNull(maybeTag);
        Assert.assertEquals(tag.getId(), maybeTag.getId());
        Assert.assertEquals(tag.getTag(), maybeTag.getTag());
    }

    @Test
    public void testFindByNameFake() {
        Tag maybeTag = tagDao.findByName("fake");

        Assert.assertNull(maybeTag);
    }

    @Test
    public void testCreate() {
        final String name = "Test";

        final Tag tag = tagDao.create(name);

        Assert.assertNotNull(tag);
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "tags", "tag = '" + name + "'"));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateInvalid() {
        final String name = JdbcTestUtils.Preexisting.Tags.TAG.getTag();

        tagDao.create(name);
    }

    @Test
    public void testDeleteTagById() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        tagDao.delete(tag);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(em, "tags", "id = " + tag.getId()));
    }

    @Test
    public void testGetTags() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;
        final Tag tag3 = new Tag("fakeTag");

        List<Tag> tags = tagDao.getTags(List.of(tag.getTag(), tag2.getTag(), tag3.getTag()));

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(em, "tags"), tags.size());
        Assert.assertFalse(tags.contains(tag3));
    }

    @Test
    public void testGetTagsNull() {
        List<Tag> tags = tagDao.getTags(null);

        Assert.assertEquals(0, tags.size());
    }

    @Test
    public void testGetTagsEmpty() {
        List<Tag> tags = tagDao.getTags(List.of());

        Assert.assertEquals(0, tags.size());
    }

    @Test
    public void testGetTrending() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;

        List<Tag> tags = tagDao.getTrending();

        Assert.assertEquals(2, tags.size());
        Assert.assertEquals(tag, tags.getFirst());
        Assert.assertEquals(tag2, tags.getLast());
    }
}
