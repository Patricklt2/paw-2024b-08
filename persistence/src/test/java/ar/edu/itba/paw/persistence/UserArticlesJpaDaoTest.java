package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.util.JsonExpectationsHelper;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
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
@Sql(scripts = "classpath:reports.sql")
@Sql(scripts = "classpath:articles.sql")
@Sql(scripts = "classpath:communities.sql")
@Sql(scripts = "classpath:threads.sql")
@Sql(scripts = "classpath:answers.sql")
@Sql(scripts = "classpath:upvotes.sql")
public class UserArticlesJpaDaoTest {
    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserArticleJpaDao userArticleDao;

    @Before
    public void setup() {
        em.clear();
        JdbcTestUtils.Preexisting.setup();
    }

    @Test
    public void testCreate() {
        final User human = JdbcTestUtils.Preexisting.Users.HUMAN;
        final String name = "Hell to the divers";
        final String body = "In hell";
        final List<Tag> tags = List.of(JdbcTestUtils.Preexisting.Tags.TAG);
        final List<Image> images = List.of(JdbcTestUtils.Preexisting.Images.USED);
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;

        UserArticle article = userArticleDao.create(human, name, body, tags, images, community);

        Assert.assertNotNull(article);
        Assert.assertEquals(name, article.getTitle());
        Assert.assertEquals(body, article.getBody());
        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "articles", String.format("title = '%s'", name)));
    }

    @Test(expected = InvalidEntryException.class)
    public void testCreateDuplicated() {
        userArticleDao.create(
                JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE.getUser(),
                JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE.getTitle(),
                JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE.getBody(),
                JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE.getTags().stream().toList(),
                List.of(JdbcTestUtils.Preexisting.Images.USED),
                JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE.getCommunity()
        );
    }

    @Test
    public void testFindById() {
        final UserArticle article = JdbcTestUtils.Preexisting.Articles.REPUBLIC_MANIFEST;

        UserArticle maybeArticle = userArticleDao.find(article.getId());

        Assert.assertNotNull(maybeArticle);
        Assert.assertEquals(article, maybeArticle);
    }


    @Test
    public void testHideThreadById() {
        final UserArticle article = em.find(UserArticle.class, JdbcTestUtils.Preexisting.Articles.REPUBLIC_MANIFEST.getId());

        userArticleDao.hide(article);

        Assert.assertEquals(1,
                JdbcTestUtils.countRowsInTableWhere(em, "article_hidden", "article_id = " + article.getId()));
    }

    @Test
    public void testUnhideThreadById() {
        final UserArticle article = em.find(UserArticle.class, JdbcTestUtils.Preexisting.Articles.BOTTI_WARFARE.getId());

        userArticleDao.unhide(article);

        Assert.assertEquals(0,
                JdbcTestUtils.countRowsInTableWhere(em, "article_hidden", "article_id = " + article.getId()));
    }

    @Test
    public void testGetByCommunityPaginatedCreatedAtAsc() {
        final Community community = JdbcTestUtils.Preexisting.Communities.HELLDIVERS;
        final UserArticle article = JdbcTestUtils.Preexisting.Articles.REPUBLIC_MANIFEST;

        List<UserArticle> articles = userArticleDao
                .getByCommunityPaginatedCreatedAtAsc(community, 1, 10).getContent();

        Assert.assertEquals(1, articles.size());
        Assert.assertEquals(article, articles.getLast());
    }

    @Test
    public void testGetByCommunityPaginatedCreatedAtDesc() {
        final Community community = JdbcTestUtils.Preexisting.Communities.AUTOMATONS;
        final UserArticle article = JdbcTestUtils.Preexisting.Articles.AUTOMATON_WARFARE;

        List<UserArticle> articles = userArticleDao
                .getByCommunityPaginatedCreatedAtDesc(community, 1, 10).getContent();

        Assert.assertEquals(1, articles.size());
        Assert.assertEquals(article, articles.getFirst());
    }
}
