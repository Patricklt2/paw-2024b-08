package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Tag;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;

@Transactional
@Rollback
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(scripts = "classpath:roles.sql")
@Sql(scripts = "classpath:images.sql")
@Sql(scripts = "classpath:languages.sql")
@Sql(scripts = "classpath:users.sql")
@Sql(scripts = "classpath:tags.sql")
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
@Sql(scripts = "classpath:articles.sql")
public class CommunityJdbcDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private CommunityJdbcDao communityDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreate() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final String COMMUNITY_NAME = "test";
        final Image image = JdbcTestUtils.Preexisting.Images.USED;
        final List<Tag> tags = List.of(JdbcTestUtils.Preexisting.Tags.TAG);
        final Set<Tag> tags_set = Set.of(JdbcTestUtils.Preexisting.Tags.TAG);
        final String description = "test description";

        Community community = communityDao.create(user, COMMUNITY_NAME, image, tags, description);

        Assert.assertNotNull(community);
        Assert.assertEquals(COMMUNITY_NAME, community.getCommunity());
        Assert.assertEquals(user, community.getCreator());
        Assert.assertEquals(image.getId(), community.getCommunityPicture());
        Assert.assertEquals(tags_set, community.getTags());
        Assert.assertEquals(description, community.getDescription());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "communities",
                        "id = " + community.getId() + " AND community = '" + COMMUNITY_NAME + "'"));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateDuplicate() {
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final String COMMUNITY_NAME = JdbcTestUtils.Preexisting.Communities.HELLDIVERS.getCommunity();
        final Image image = JdbcTestUtils.Preexisting.Images.USED;
        final List<Tag> tags = List.of(JdbcTestUtils.Preexisting.Tags.TAG);
        final String description = "test description";

        communityDao.create(user, COMMUNITY_NAME, image, tags, description);
    }

    @Test
    public void testFindByName() {
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;

        Community maybeCommunity = communityDao.findByName(community.getCommunity());

        Assert.assertNotNull(maybeCommunity);
        Assert.assertEquals(community, maybeCommunity);
    }

    @Test
    public void testFindByFakeName() {
        Community maybeCommunity = communityDao.findByName("fake");

        Assert.assertNull(maybeCommunity);
    }

    @Test
    public void testGetAllCommunitiesPaginated() {
        final Community c1 = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;
        final Community c2 = JdbcTestUtils.Preexisting.Communities.TERMINIDS;

        List<Community> communities = communityDao.getAllCommunitiesPaginated(1, 10).getContent();

        Assert.assertEquals(2, communities.size());
        Assert.assertEquals(c1, communities.getFirst());
        Assert.assertEquals(c2, communities.getLast());
    }

    @Test
    @Ignore("The thread must be from the last week, so it's untestable unless we change the preexistings everyday")
    public void testGetOneWeeklyThreadPerCommunity() {
    }

    @Test
    public void testSetCommunityPicture() {
        final Community community = em.find(Community.class, JdbcTestUtils.Preexisting.Communities.HELLDIVERS.getId());
        final Image image = em.find(Image.class, JdbcTestUtils.Preexisting.Images.UNUSED.getId());

        communityDao.setCommunityPicture(community, image);

        Assert.assertEquals(image.getId(), community.getCommunityPicture());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "communities",
                        "id = " + community.getId() + " AND image_id = " + image.getId()));
    }

    @Test
    public void testOpenCommunity() {
        final Community community = em.find(Community.class, JdbcTestUtils.Preexisting.Communities.AUTOMATONS.getId());

        communityDao.openCommunity(community);

        Assert.assertFalse(community.isClosed());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "communities",
                        "id = " + community.getId() + " AND is_closed = FALSE"));
    }

    @Test
    public void testCloseCommunity() {
        final Community community = em.find(Community.class, JdbcTestUtils.Preexisting.Communities.TERMINIDS.getId());

        communityDao.closeCommunity(community);

        Assert.assertTrue(community.isClosed());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "communities",
                        "id = " + community.getId() + " AND is_closed = TRUE"));
    }

    @Test
    public void testDeleteCommunity() {
        final Community community = em.find(Community.class, JdbcTestUtils.Preexisting.Communities.HELLDIVERS.getId());

        // How dare you close Helldivers!?
        communityDao.deleteCommunity(community);

        Assert.assertEquals(0,
                JdbcTestUtils.countRowsInTableWhere(em, "communities",
                        "id = " + community.getId()));
    }

    @Test
    public void testUserInCommunity(){
        final User user = JdbcTestUtils.Preexisting.Users.HUMAN;
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;

        Assert.assertTrue(communityDao.userIsInCommunity(user, community));
    }

    @Test
    public void testUserNotInCommunity(){
        final User user = JdbcTestUtils.Preexisting.Users.BOTTI;
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;

        Assert.assertFalse(communityDao.userIsInCommunity(user, community));
    }
}
