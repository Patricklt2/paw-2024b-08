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
    @Deprecated
    public void testGetAll() {
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;

        List<Tag> tags = tagDao.getAll();

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(jdbcTemplate, "tags"), tags.size());
        Assert.assertTrue(tags.stream().anyMatch(e -> e.getTag().equals(tag.getTag())));
    }

    @Test
    public void testGetAllPaginated(){
        final Tag tag = JdbcTestUtils.Preexisting.Tags.TAG;
        Pagination<Tag> tags = tagDao.getAllPaginated(1,10);

        Assert.assertEquals(JdbcTestUtils.countRowsInTable(jdbcTemplate, "tags"), tags.getContent().size());
        Assert.assertTrue(tags.getContent().stream().anyMatch(e -> e.getTag().equals(tag.getTag())));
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
}
