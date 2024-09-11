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
    private final static UserAnswer ANSWER = new UserAnswer(ID, USER, ID, BODY, CREATED_AT);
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
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(tagServiceMock.findByName(TAG.getTag())).thenReturn(Optional.of(TAG));
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT))
                .thenReturn(THREAD);

        UserThread userThread = userThreadService.create(USER, TITLE, BODY, List.of(TAG.getTag()), BYTES_LIST);

        Assert.assertEquals(THREAD, userThread);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        Mockito.when(tagServiceMock.findByName(TAG.getTag())).thenReturn(Optional.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(userThreadDaoMock.create(USER, TITLE, BODY, TAGS, ATTACHMENT))
                .thenThrow(InvalidEntryException.class);

        userThreadService.create(USER, TITLE, BODY, List.of(TAG.getTag()), BYTES_LIST);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalidTag() {
        Mockito.when(tagServiceMock.findByName(Mockito.eq("AAA"))).thenReturn(Optional.empty());

        userThreadService.create(USER, TITLE, BODY, List.of("AAA"), BYTES_LIST);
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
        userThreadService.markCorrect(THREAD, new UserAnswer(ID, USER, 2L, BODY, CREATED_AT));
    }

    @Test
    public void testFindByUserP(){
        Mockito.when(userThreadDaoMock.findByUserIdPaginated(ID,1,10))
                .thenReturn(new Pagination<>(List.of(THREAD),1,10,1));
        Pagination<UserThread> userThreads = userThreadService
                .findByUserPaginated(new User(USER.getId(),USER.getEmail()),1,10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }

    @Test
    public void testFindByTagsP(){
        Mockito.when(userThreadDaoMock.findByTagsIdsPaginated(List.of(ID),1,10))
                .thenReturn(new Pagination<>(List.of(THREAD),1,10,1));
        Pagination<UserThread> userThreads = userThreadService.findByTagsPaginated(TAGS,1,10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }

    @Test
    public void testGetP(){
        Mockito.when(userThreadDaoMock.getPaginated(1, 10))
                .thenReturn(new Pagination<>(List.of(THREAD),1,10,1));

        Pagination<UserThread> userThreads = userThreadService.getPaginated(1, 10);

        Assert.assertEquals(1, userThreads.getContent().size());
        Assert.assertEquals(THREAD, userThreads.getContent().getFirst());
    }

    //Everything below this line is deprecated and will be deleted in the near future
    @Test
    @Deprecated
    public void testFindByUser() {
        Mockito.when(userThreadDaoMock.findByUserId(ID)).thenReturn(List.of(THREAD));
        List<UserThread> userThreads = userThreadService.findByUser(new User(USER.getId(),USER.getEmail()));

        Assert.assertEquals(1, userThreads.size());
        Assert.assertEquals(THREAD, userThreads.getFirst());
    }

    @Test
    @Deprecated
    public void testFindByTags() {
        Mockito.when(userThreadDaoMock.findByTagsIds(List.of(ID))).thenReturn(List.of(THREAD));
        List<UserThread> userThreads = userThreadService.findByTags(TAGS);

        Assert.assertEquals(1, userThreads.size());
        Assert.assertEquals(THREAD, userThreads.getFirst());
    }

    @Test
    @Deprecated
    public void testCount() {
        Mockito.when(userThreadDaoMock.count()).thenReturn(1L);

        long count = userThreadService.count();

        Assert.assertEquals(1, count);
    }

    @Test
    @Deprecated
    public void testGet() {
        Mockito.when(userThreadDaoMock.get(1, 10)).thenReturn(List.of(THREAD));

        List<UserThread> userThreads = userThreadService.get(1, 10);

        Assert.assertEquals(1, userThreads.size());
        Assert.assertEquals(THREAD, userThreads.getFirst());
    }

    @Test(expected = IllegalArgumentException.class)
    @Deprecated
    public void testGetInvalid() {
        userThreadService.get(0, 0);
    }
}
