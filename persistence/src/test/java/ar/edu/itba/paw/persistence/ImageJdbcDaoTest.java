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
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:threads.sql")
public class ImageJdbcDaoTest {
    private static final Image PREEXISTING_IMAGE = new Image(1, "I".getBytes());
    private static final Image PREEXISTING_IMAGE_UNUSED = new Image(2, "H".getBytes());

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
        Optional<Image> maybeImage = imageDao.findById(PREEXISTING_IMAGE.getId());

        Assert.assertTrue(maybeImage.isPresent());
        Assert.assertEquals(PREEXISTING_IMAGE.getId(), maybeImage.get().getId());
        Assert.assertArrayEquals(PREEXISTING_IMAGE.getContent(), maybeImage.get().getContent());
    }

    @Test
    public void testFindByIdNotExisting() {
        Optional<Image> maybeImage = imageDao.findById(0);

        Assert.assertTrue(maybeImage.isEmpty());
    }

    @Test
    public void testDelete() {
        imageDao.delete(PREEXISTING_IMAGE_UNUSED.getId());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "images",
                String.format("id = %d", PREEXISTING_IMAGE_UNUSED.getId())));
    }

    @Test(expected = InvalidEntryException.class)
    public void testDeleteInUse() {
        imageDao.delete(PREEXISTING_IMAGE.getId());
    }
}
