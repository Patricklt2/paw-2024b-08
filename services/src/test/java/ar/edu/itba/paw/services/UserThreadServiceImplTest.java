package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.UserThreadJdbcDao;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class UserThreadServiceImplTest {
    private final static long ID = 1L;
    private final static long CORRECT = 1L;

    private final static String EMAIL = "user@itba.edu.ar";
    private final static String BODY = "Testing random body";
    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };

    private final static Timestamp CREATED_AT = new Timestamp(0);

    private final static UserWithoutRoles USER = new UserWithoutRoles(ID, EMAIL);
    private final static UserThread THREAD = new UserThread(ID, USER, TITLE, BODY, CREATED_AT, CORRECT);
    private final static UserAnswer ANSWER = new UserAnswer(ID, USER, ID, BODY, CREATED_AT, List.of());
    private final static Image IMG = new Image(ID, BYTES);
    private final static Tag TAG = new Tag(ID, "Logica");

    private final static List<byte[]> BYTES_LIST = List.of(BYTES);
    private final static List<Image> ATTACHMENT = List.of(new Image(ID, BYTES));
    private final static List<Long> ATTACHMENTS_ID = ATTACHMENT.stream().map(Image::getId).toList();
    private final static List<Tag> TAGS = List.of(TAG);

    @InjectMocks
    private UserThreadServiceImpl userThreadService;

    @Mock
    private UserThreadJdbcDao userThreadDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @Mock
    private TagService tagServiceMock;

    @BeforeClass
    public static void setUp() {
        THREAD.setAttachments(ATTACHMENTS_ID);
        THREAD.setTags(TAGS);
    }

    @Test
    public void testCreate() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT))
                .thenReturn(THREAD);

        UserThread userThread = userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST);

        Assert.assertEquals(THREAD, userThread);
    }

    public void testCreateFilteredTag() {
        final List<String> tags = List.of("AAA", TAG.getTag());
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT))
                .thenReturn(THREAD);

        final UserThread userThread = userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST);

        Assert.assertEquals(THREAD, userThread);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT))
                .thenThrow(InvalidEntryException.class);

        userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalidTag() {
        final List<String> tags = List.of("AAA");
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(List.of());

        userThreadService.create(USER, TITLE, BODY, tags, BYTES_LIST);
    }

    @Test
    public void testFindById() {
        Mockito.when(userThreadDaoMock.findById(ID)).thenReturn(Optional.of(THREAD));
        Optional<UserThread> userThread = userThreadService.findById(ID);

        Assert.assertTrue(userThread.isPresent());
        Assert.assertEquals(THREAD, userThread.get());
    }

    @Test
    public void testMarkCorrect() {
        userThreadService.markCorrect(THREAD, ANSWER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMarkCorrectInvalid() {
        userThreadService.markCorrect(THREAD, new UserAnswer(ID, USER, 2L, BODY, CREATED_AT, List.of()));
    }

    @Test
    public void testFindByUserP() {
        Mockito.when(userThreadDaoMock.findByUserIdPaginated(ID, 1, 10))
                .thenReturn(new Pagination<>(List.of(THREAD), 1, 10, 1));
        Pagination<UserThread> userThreads = userThreadService
                .findByUserPaginated(new User(USER.getId(), USER.getEmail()), 1, 10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }

    @Test
    public void testFindByTagsP() {
        Mockito.when(userThreadDaoMock.findByTagsIdsPaginated(List.of(ID), 1, 10))
                .thenReturn(new Pagination<>(List.of(THREAD), 1, 10, 1));
        Pagination<UserThread> userThreads = userThreadService.findByTagsPaginated(TAGS, 1, 10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }

    @Test
    public void testGetP() {
        Mockito.when(userThreadDaoMock.getPaginated(1, 10))
                .thenReturn(new Pagination<>(List.of(THREAD), 1, 10, 1));

        Pagination<UserThread> userThreads = userThreadService.getPaginated(1, 10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }
}
