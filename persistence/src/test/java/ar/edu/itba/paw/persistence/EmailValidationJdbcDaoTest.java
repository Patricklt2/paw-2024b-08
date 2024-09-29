package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.Optional;

@Transactional
@Repository
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:email_validation.sql")
public class EmailValidationJdbcDaoTest {

    @Autowired
    private EmailValidationDao emailValidationDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreate() {
        final EmailValidation emailValidation = emailValidationDao.create(3L, "testToken");

        Assert.assertNotNull(emailValidation);
        Assert.assertEquals("testToken", emailValidation.getToken());
        Assert.assertEquals(3L, emailValidation.getId().longValue());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "email_validation", "user_id = 3"));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateInvalid() {
        emailValidationDao.create(2L, "testToken");
    }

    @Test
    public void testFindById() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        Optional<EmailValidation> emailValidation = emailValidationDao.findById(1L);

        Assert.assertTrue(emailValidation.isPresent());
        Assert.assertEquals(ev1.getToken(), emailValidation.get().getToken());
        Assert.assertEquals(ev1.getId(), emailValidation.get().getId());
    }

    @Test
    public void testFindByToken() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        Optional<EmailValidation> emailValidation = emailValidationDao.findByToken(ev1.getToken());

        Assert.assertTrue(emailValidation.isPresent());
        Assert.assertEquals(ev1.getToken(), emailValidation.get().getToken());
        Assert.assertEquals(ev1.getId(), emailValidation.get().getId());
    }

    @Test
    public void testGetToken() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        Optional<String> tok = emailValidationDao.getToken(1L);

        Assert.assertTrue(tok.isPresent());
        Assert.assertEquals(ev1.getToken(), tok.get());
    }

    @Test
    public void testDeleteById() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        emailValidationDao.deleteById(ev1.getId());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "email_validation", "user_id = 1"));
    }

    @Test
    public void testDeleteByToken() {
        final EmailValidation ev1 = JdbcTestUtils.Preexisting.EmailValidations.EV1;

        emailValidationDao.deleteByToken(ev1.getToken());

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "email_validation", "user_id = 1"));
    }
}
