package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Repository
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:email_validation.sql")
public class EmailValidationJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private EmailValidationDao emailValidationDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreate() {
        final User user = em.find(User.class, JdbcTestUtils.Preexisting.Users.BOTTI.getId());

        final EmailValidation emailValidation = emailValidationDao.create(user, "testToken");

        Assert.assertNotNull(emailValidation);
        Assert.assertEquals("testToken", emailValidation.getToken());
        Assert.assertEquals(user, emailValidation.getUser());
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "email_validation", "user_id = 3"));
    }

    @Test
    public void testFindById() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        EmailValidation emailValidation = emailValidationDao.find(1L);

        Assert.assertNotNull(emailValidation);
        Assert.assertEquals(ev1, emailValidation);
    }

    @Test
    public void testFindByToken() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        EmailValidation emailValidation = emailValidationDao.findByToken(ev1.getToken());

        Assert.assertNotNull(emailValidation);
        Assert.assertEquals(ev1, emailValidation);
    }

    @Test
    public void testDelete() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        emailValidationDao.delete(ev1);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(em, "email_validation", "user_id = 1"));
    }
}
