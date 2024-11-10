package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.UserArticleDao;
import ar.edu.itba.paw.persistence.UserArticleJpaDao;
import org.checkerframework.checker.units.qual.C;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Set;

@RunWith(MockitoJUnitRunner.class)
public class UserArticleServiceImplTest {
    private final static long ID = 1L;

    private final static String EMAIL = "user@itba.edu.ar";
    private final static String BODY = "Testing random body";
    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };

    private final static Image IMG = new Image(BYTES);

    private final static List<byte[]> BYTES_LIST = List.of(BYTES);
    private final static List<Image> ATTACHMENT = List.of(IMG);
    private final static Set<Image> ATTACHMENTS_SET = Set.of(IMG);

    private final static Tag TAG = new Tag("Logica");
    private final static List<Tag> TAGS = List.of(TAG);
    private final static Set<Tag> TAGS_SET = Set.of(TAG);

    private final static User USER = new User(EMAIL, "pswd", Set.of());

    private final static Community COMMUNITY = new Community(USER, IMG, TITLE, Set.of(), BODY);

    private final static UserArticle ARTICLE = new UserArticle(USER, TITLE, BODY, ATTACHMENTS_SET, TAGS_SET, COMMUNITY);

    @InjectMocks
    private UserArticleServiceImpl userArticleService;

    @Mock
    private UserArticleJpaDao userArticleDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @Mock
    private TagService tagServiceMock;

    @Mock
    private CommunityService communityServiceMock;

    @Test
    public void testCreate() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(TAGS);
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityServiceMock.findByName(TITLE)).thenReturn(COMMUNITY);
        Mockito.when(userArticleDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT, COMMUNITY))
                .thenReturn(ARTICLE);

        UserArticle userArticle = userArticleService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);

        Assert.assertEquals(ARTICLE, userArticle);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityServiceMock.findByName(TITLE)).thenReturn(COMMUNITY);
        Mockito.when(userArticleDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT, COMMUNITY))
                .thenThrow(InvalidEntryException.class);

        userArticleService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalidTag() {
        final List<String> tags = List.of("AAA");
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(List.of());

        userArticleService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidCommunity() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(TAGS);
        Mockito.when(communityServiceMock.findByName(TITLE)).thenReturn(null);

        userArticleService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);
    }

    @Test
    public void testFind() {
        Mockito.when(userArticleService.find(ID)).thenReturn(ARTICLE);

        UserArticle userArticle = userArticleService.find(ID);

        Assert.assertNotNull(userArticle);
        Assert.assertEquals(ARTICLE, userArticle);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHideInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userArticleDaoMock).hide(ARTICLE);

        userArticleService.hide(ARTICLE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnhideInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userArticleDaoMock).unhide(ARTICLE);

        userArticleService.unhide(ARTICLE);
    }

    @Test
    public void testHide() {
        userArticleService.hide(ARTICLE);
    }

    @Test
    public void testUnhide() {
        userArticleService.unhide(ARTICLE);
    }
}
