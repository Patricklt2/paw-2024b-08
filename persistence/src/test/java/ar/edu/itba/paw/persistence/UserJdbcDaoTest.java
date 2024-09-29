package ar.edu.itba.paw.persistence;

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

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserWithoutRoles;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:images.sql")
public class UserJdbcDaoTest {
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
        final String NEW_PSWD = "123";

        User user = userDao.create(NEW_EMAIL, NEW_PSWD);

        Assert.assertNotNull(user);
        Assert.assertEquals(NEW_EMAIL, user.getEmail());
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users",
                String.format("email = '%s'", NEW_EMAIL)));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateDuplicated() throws SQLException {
        userDao.create(JdbcTestUtils.Preexisting.Users.HUMAN.getEmail(), "pswd");
    }

    @Test
    public void testFindById() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        Optional<User> maybeUser = userDao.findById(user.getId());

        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(user.getId(), maybeUser.get().getId());
    }

    @Test
    public void testFindByEmail() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        Optional<User> maybeUser = userDao.findByEmail(user.getEmail());

        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(user.getEmail(), maybeUser.get().getEmail());
    }

    @Test
    public void testGetPasswordHash() throws SQLException {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        Optional<String> maybePswd = userDao.getPasswordHash(user.getId());

        Assert.assertTrue(maybePswd.isPresent());
        Assert.assertEquals(JdbcTestUtils.Preexisting.Users.PASSWORD, maybePswd.get());
    }

    @Test
    public void testGetAllUsersPaginated() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        Pagination<User> users = userDao.getAllUsersPaginated(1, 10);

        Assert.assertEquals(3, users.getTotal());
        Assert.assertTrue(users.getContent().contains(user));
    }

    @Test
    public void testGetAllBlockedUsersPaginated() {
        final UserWithoutRoles user = JdbcTestUtils.Preexisting.Users.BOT_ROLELESS;

        Pagination<User> users = userDao.getAllBlockedUsersPaginated(1, 10);

        Assert.assertEquals(1, users.getTotal());
        Assert.assertEquals(user, users.getContent().getFirst());
    }

    @Test
    public void testSetUserRole() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final Roles role = Roles.ADMIN;

        userDao.setUserRole(user.getId(), role);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "user_roles",
                "user_id = " + user.getId() + " AND role_id = (SELECT id FROM roles WHERE role = '" + role + "')"));
    }

    @Test
    public void testRemoveUserRole() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Roles role = Roles.USER;

        userDao.removeUserRole(user.getId(), role);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "user_roles",
                "user_id = " + user.getId() + " AND role_id = (SELECT id FROM roles WHERE role = '" + role + "')"));
    }

    @Test
    public void testSetUserPicture() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Image image = JdbcTestUtils.Preexisting.Images.UNUSED;

        userDao.setUserPicture(user.getId(), image.getId());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "users",
                "id = " + user.getId() + " AND image_id = '" + image.getId() + "'"));
    }
}
