package ar.edu.itba.paw.persistence;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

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

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:threads.sql")
public class ImageJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private ImageJdbcDao imageDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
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

        Image maybeImage = imageDao.find(image.getId());

        Assert.assertNotNull(maybeImage);
        Assert.assertEquals(image, maybeImage);
    }

    @Test
    public void testFindByIdNotExisting() {
        Image maybeImage = imageDao.find(0);

        Assert.assertNull(maybeImage);
    }

    @Test
    public void testDelete() {
        final Image image = JdbcTestUtils.Preexisting.Images.UNUSED;

        imageDao.delete(image);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(em, "images",
                String.format("id = %d", image.getId())));
    }

    @Test(expected = InvalidEntryException.class)
    public void testDeleteInUse() {
        final Image image = em.find(Image.class, JdbcTestUtils.Preexisting.Images.USED.getId());

        imageDao.delete(image);
    }
}
