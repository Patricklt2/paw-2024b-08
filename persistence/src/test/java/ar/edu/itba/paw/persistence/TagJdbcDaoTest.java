package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.Pagination;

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

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:tags.sql")
public class TagJdbcDaoTest {
    @Autowired
    private TagJdbcDao tagDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testGetAllPaginated() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        Pagination<Tag> tags = tagDao.getAllPaginated(1, 10);

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(jdbcTemplate, "tags"), tags.getContent().size());
        Assert.assertTrue(tags.getContent().stream().anyMatch(e -> e.getTag().equals(tag.getTag())));
    }

    @Test
    public void testGetAll() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;

        List<Tag> tags = tagDao.getAll();

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(jdbcTemplate, "tags"), tags.size());
        Assert.assertTrue(tags.contains(tag));
        Assert.assertTrue(tags.contains(tag2));
    }

    @Test
    public void testFindById() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        Optional<Tag> maybeTag = tagDao.findById(tag.getId());

        Assert.assertTrue(maybeTag.isPresent());
        Assert.assertEquals(tag.getId(), maybeTag.get().getId());
        Assert.assertEquals(tag.getTag(), maybeTag.get().getTag());
    }

    @Test
    public void testFindByIdFake() {
        Optional<Tag> maybeTag = tagDao.findById(0);

        Assert.assertTrue(maybeTag.isEmpty());
    }

    @Test
    public void testFindByName() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        Optional<Tag> maybeTag = tagDao.findByName(tag.getTag());

        Assert.assertTrue(maybeTag.isPresent());
        Assert.assertEquals(tag.getId(), maybeTag.get().getId());
        Assert.assertEquals(tag.getTag(), maybeTag.get().getTag());
    }

    @Test
    public void testFindByNameFake() {
        Optional<Tag> maybeTag = tagDao.findByName("fake");

        Assert.assertTrue(maybeTag.isEmpty());
    }

    @Test
    public void testCreate() {
        final String name = "Test";

        final Tag tag = tagDao.create(name);

        Assert.assertNotNull(tag);
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "tags", "tag = '" + name + "'"));
    }

    @Test
    public void testDeleteTagById() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        tagDao.deleteTagById(tag.getId());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "tags", "id = " + tag.getId()));
    }

    @Test
    public void testGetChildTagsByParentId() {
        final Tag parent = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag child = JdbcTestUtils.Preexisting.Tags.TAG2;

        final List<Tag> childTag = tagDao.getChildTagsByParentId(parent.getId());

        Assert.assertEquals(1, childTag.size());
        Assert.assertEquals(child, childTag.get(0));
    }

    @Test
    public void testGetTopLevelTags() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        final List<Tag> tags = tagDao.getTopLevelTags();

        Assert.assertEquals(1, tags.size());
        Assert.assertEquals(tag, tags.get(0));
    }

    @Test
    public void testRemoveTagHierarchy() {
        final Tag parent = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag child = JdbcTestUtils.Preexisting.Tags.TAG2;

        tagDao.removeTagHierarchy(child, parent);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "tag_hierarchy",
                "tag_id = " + child.getId() + " AND category_id = " + parent.getId()));
    }

    @Test
    public void testSetTagHierarchy() {
        final Tag parent = JdbcTestUtils.Preexisting.Tags.TAG2;
        final Tag child = JdbcTestUtils.Preexisting.Tags.TAG;

        tagDao.setTagHierarchy(child, parent);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "tag_hierarchy",
                "tag_id = " + child.getId() + " AND category_id = " + parent.getId()));
    }

    @Test
    public void testGetTags() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        final Tag tag2 = JdbcTestUtils.Preexisting.Tags.TAG2;
        final Tag tag3 = JdbcTestUtils.Preexisting.Tags.TAG3;

        List<Tag> tags = tagDao.getTags(List.of(tag.getTag(), tag2.getTag(), tag3.getTag()));

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(jdbcTemplate, "tags"), tags.size());
        Assert.assertFalse(tags.contains(tag3));
    }
}
