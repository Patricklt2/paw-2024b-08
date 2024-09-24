package ar.edu.itba.paw.persistence;

import java.util.Optional;

import javax.sql.DataSource;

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

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:threads.sql")
public class ImageJdbcDaoTest {
    @Autowired
    private ImageJdbcDao imageDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreate() {
        final byte[] NEW_IMAGE = "N".getBytes();

        Image image = imageDao.create(NEW_IMAGE);

        Assert.assertNotNull(image);
        Assert.assertArrayEquals(NEW_IMAGE, image.getContent());
    }

    @Test
    public void testFindById() {
        final Image image = JdbcTestUtils.Preexisting.Images.USED;

        Optional<Image> maybeImage = imageDao.findById(image.getId());

        Assert.assertTrue(maybeImage.isPresent());
        Assert.assertEquals(image.getId(), maybeImage.get().getId());
        Assert.assertArrayEquals(image.getContent(), maybeImage.get().getContent());
    }

    @Test
    public void testFindByIdNotExisting() {
        Optional<Image> maybeImage = imageDao.findById(0);

        Assert.assertTrue(maybeImage.isEmpty());
    }

    @Test
    public void testDelete() {
        final Image image = JdbcTestUtils.Preexisting.Images.UNUSED;

        imageDao.delete(image.getId());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "images",
                String.format("id = %d", image.getId())));
    }

    @Test(expected = InvalidEntryException.class)
    public void testDeleteInUse() {
        imageDao.delete(JdbcTestUtils.Preexisting.Images.USED.getId());
    }
}
