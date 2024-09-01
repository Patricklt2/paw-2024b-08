/** package ar.edu.itba.paw.persistence;

import java.sql.SQLException;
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

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:users.sql")
public class UserJdbcDaoTest {
    private static final Long PREEXISTING_USER_ID = 1L;
    private static final String EMAIL = "user@itba.edu.ar";
    private static final String PASSWORD = "123";

    @Autowired
    private UserJdbcDao userDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreate() throws SQLException {
        final String NEW_EMAIL = "test@itba.edu.ar";

        User user = userDao.create(NEW_EMAIL, PASSWORD);

        Assert.assertNotNull(user);
        Assert.assertEquals(NEW_EMAIL, user.getEmail());
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users",
                String.format("email = '%s'", NEW_EMAIL)));
    }

    @Test
    public void testFindById() throws SQLException {
        Optional<User> maybeUser = userDao.findByID(PREEXISTING_USER_ID);

        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(PREEXISTING_USER_ID, maybeUser.get().getId());
    }

    @Test
    public void testFindByEmail() throws SQLException {
        Optional<User> maybeUser = userDao.findByEmail(EMAIL);

        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(EMAIL, maybeUser.get().getEmail());
    }
}

 **/
