package ar.edu.itba.paw.persistence;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.*;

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

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

import java.util.List;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:communities.sql")
public class UserJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserJdbcDao userDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreate() {
        final String NEW_EMAIL = "test@itba.edu.ar";
        final String NEW_PSWD = "123";

        User user = userDao.create(NEW_EMAIL, NEW_PSWD, Languages.Type.EN.get());

        Assert.assertNotNull(user);
        Assert.assertEquals(NEW_EMAIL, user.getEmail());
        Assert.assertEquals(NEW_PSWD, user.password());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "users", String.format("email = '%s'", NEW_EMAIL)));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateDuplicated() {
        userDao.create(JdbcTestUtils.Preexisting.Users.HUMAN.getEmail(), "pswd", Languages.Type.EN.get());
    }

    @Test
    public void testFindById() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        User maybeUser = userDao.find(user.getId());

        Assert.assertNotNull(maybeUser);
        Assert.assertEquals(user, maybeUser);
    }

    @Test
    public void testFindByEmail() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;

        User maybeUser = userDao.findByEmail(user.getEmail());

        Assert.assertNotNull(maybeUser);
        Assert.assertEquals(user.getEmail(), maybeUser.getEmail());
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
        final User user = JdbcTestUtils.Preexisting.Users.BOT;

        Pagination<User> users = userDao.getAllBlockedUsersPaginated(1, 10);

        Assert.assertEquals(1, users.getTotal());
        Assert.assertEquals(user, users.getContent().getFirst());
    }

    @Test
    public void testGetAllUsersByCommunity() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;
        Pagination<User> users = userDao.getAllUsersByCommunityPaginated(1, 10, community);

        Assert.assertEquals(3, users.getTotal());
        Assert.assertTrue(users.getContent().contains(user));
    }

    @Test
    public void testGetAllUsersByScore() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        Pagination<User> users = userDao.getAllUsersPaginatedScore(1, 10);

        Assert.assertEquals(3, users.getTotal());
        Assert.assertTrue(users.getContent().contains(user));
    }

    @Test
    public void testSetUserRole() {
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final Roles role = Roles.Type.ADMIN.get();

        userDao.setUserRole(user, role);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "user_roles",
                "user_id = " + user.getId() + " AND role_id = (SELECT id FROM roles WHERE role = '" + role + "')"));
    }

    @Test
    public void testRemoveUserRole() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Roles role = Roles.Type.USER.get();

        userDao.removeUserRole(user, role);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(em, "user_roles",
                "user_id = " + user.getId() + " AND role_id = (SELECT id FROM roles WHERE role = '" + role + "')"));
    }

    @Test
    public void testSetUserPicture() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Image image = JdbcTestUtils.Preexisting.Images.UNUSED;

        userDao.setUserPicture(user, image);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "users",
                "id = " + user.getId() + " AND image_id = '" + image.getId() + "'"));
    }

    @Test
    public void testSetUserCommunity() {
        final User user = JdbcTestUtils.Preexisting.Users.BOT;
        final Community community = JdbcTestUtils.Preexisting.Communities.AUTOMATONS;

        userDao.setUserCommunity(user, community);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "community_users",
                "user_id = " + user.getId() + " AND community_id = '" + community.getId() + "'"));
    }

    @Test
    public void testRemoveUserCommunity() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;

        userDao.removeUserCommunity(user, community);

        Assert.assertEquals(0, JdbcTestUtils.countRowsInTableWhere(em, "community_users",
                "user_id = " + user.getId() + " AND community_id = '" + community.getId() + "'"));
    }

    @Test
    public void testSetUserLanguage() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Languages language = Languages.Type.EN.get();

        userDao.setPreferredLanguage(user, language);

        Assert.assertEquals(user.getLanguage(), language);
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(em, "users",
                "id = " + user.getId() + " AND language_id = " + language.getId()));
    }

    @Test
    public void testGetLanguages() {
        final Languages language = Languages.Type.EN.get();
        final List<Languages> languagesList = userDao.getSupportedLanguages();

        Assert.assertTrue(languagesList.contains(language));
    }
}
