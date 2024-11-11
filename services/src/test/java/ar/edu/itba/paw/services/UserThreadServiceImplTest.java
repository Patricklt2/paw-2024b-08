package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.UserThreadJpaDao;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Set;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class UserThreadServiceImplTest {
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
    private final static UserThread THREAD = new UserThread(USER, TITLE, BODY, ATTACHMENTS_SET, TAGS_SET, COMMUNITY);
    private final static UserAnswer ANSWER = new UserAnswer(USER, THREAD, BODY, Set.of());

    private final static User OTHER_USER = new User(EMAIL, "pswd", Set.of());
    private final static UserThread OTHER_THREAD = new UserThread(OTHER_USER, TITLE, BODY, Set.of(), Set.of(),
            COMMUNITY);
    private final static UserAnswer OTHER_ANSWER = new UserAnswer(USER, OTHER_THREAD, BODY, Set.of());

    @InjectMocks
    private UserThreadServiceImpl userThreadService;

    @Mock
    private UserThreadJpaDao userThreadDaoMock;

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
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT, COMMUNITY))
                .thenReturn(THREAD);

        UserThread userThread = userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);

        Assert.assertEquals(THREAD, userThread);
    }

    @Test
    public void testCreateFilteredTag() {
        final List<String> tags = List.of("AAA", TAG.getTag());
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(TAGS);
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityServiceMock.findByName(TITLE)).thenReturn(COMMUNITY);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT, COMMUNITY))
                .thenReturn(THREAD);

        final UserThread userThread = userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);

        Assert.assertEquals(THREAD, userThread);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityServiceMock.findByName(TITLE)).thenReturn(COMMUNITY);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT, COMMUNITY))
                .thenThrow(InvalidEntryException.class);

        userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalidTag() {
        final List<String> tags = List.of("AAA");
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(List.of());

        userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST, TITLE);
    }

    @Test
    public void testFindById() {
        Mockito.when(userThreadDaoMock.find(ID)).thenReturn(THREAD);

        UserThread userThread = userThreadService.findById(ID);

        Assert.assertNotNull(userThread);
        Assert.assertEquals(THREAD, userThread);
    }

    @Test
    public void testMarkCorrect() {
        userThreadService.markCorrect(THREAD, ANSWER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMarkCorrectInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userThreadDaoMock).markCorrect(THREAD, OTHER_ANSWER);

        userThreadService.markCorrect(THREAD, OTHER_ANSWER);
    }

    @Test
    public void testHide() {
        userThreadService.hideThread(THREAD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHideInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userThreadDaoMock).hide(THREAD);

        userThreadService.hideThread(THREAD);
    }

    @Test
    public void testClose() {
        userThreadService.closeThread(THREAD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCloseInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userThreadDaoMock).close(THREAD);

        userThreadService.closeThread(THREAD);
    }
}
