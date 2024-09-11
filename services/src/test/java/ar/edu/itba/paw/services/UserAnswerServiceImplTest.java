package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.persistence.UserAnswerJdbcDao;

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

@RunWith(MockitoJUnitRunner.class)
public class UserAnswerServiceImplTest {
    private final static long ID = 1L;
    private final static long CORRECT = 1L;

    private final static String EMAIL = "user@itba.edu.ar";

    private final static String BODY = "Testing random body";

    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };
    private final static List<byte[]> BYTES_LIST = List.of(BYTES);

    private final static Timestamp CREATED_AT = new Timestamp(0);

    private final static List<Image> ATTACHMENT = List.of(new Image(ID, BYTES));
    private final static List<Long> ATTACHMENTS_ID = ATTACHMENT.stream().map(Image::getId).toList();

    private final static UserWithoutRoles USER = new UserWithoutRoles(ID, EMAIL);
    private final static UserThread THREAD = new UserThread(ID, USER, TITLE, BODY, CREATED_AT, CORRECT);

    private final static UserAnswer answer = new UserAnswer(ID, USER, ID, BODY, CREATED_AT);

    @InjectMocks
    private UserAnswerServiceImpl userAnswerService;

    @Mock
    private UserAnswerJdbcDao userAnswerDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @BeforeClass
    public static void setUp() {
        answer.setAttachments(ATTACHMENTS_ID);
    }

    @Test
    public void testCreate() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenReturn(answer);

        UserAnswer userAnswer = userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);
        userAnswer.setAttachments(List.of(1L));

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(answer, userAnswer);
    }

    @Test(expected = UserAlreadyRepliedException.class)
    public void testCreateDuplicated() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(InvalidEntryException.class);

        userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);
    }

    @Test
    public void testFindById() {
        Mockito.when(userAnswerDaoMock.findById(ID)).thenReturn(
                Optional.of(answer));

        Optional<UserAnswer> maybeAnswer = userAnswerService.findById(ID);

        Assert.assertTrue(maybeAnswer.isPresent());
        Assert.assertEquals(answer, maybeAnswer.get());
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(userAnswerDaoMock.findById(ID)).thenReturn(
                Optional.empty());

        Optional<UserAnswer> userAnswer = userAnswerService.findById(ID);
        Assert.assertTrue(userAnswer.isEmpty());
    }

    @Test
    public void testFindByThreadP() {
        final String BODY2 = "Testing random body 2";
        final long ID2 = 2L;

        final UserAnswer answer2 = new UserAnswer(ID2, new UserWithoutRoles(ID2,"testing@itba.edu.ar"), ID, BODY2, CREATED_AT);
        answer2.setAttachments(ATTACHMENTS_ID);

        Mockito.when(userAnswerDaoMock.findByThreadIdPaginated(ID,1,10)).thenReturn(new Pagination<>(List.of(answer, answer2),1,10,2));

        Pagination<UserAnswer> userAnswers = userAnswerService.findByThreadPaginated(THREAD,1,10);

        Assert.assertEquals(2, userAnswers.getContent().size());
        for (UserAnswer userAnswer : userAnswers.getContent()) {
            Assert.assertTrue(answer.equals(userAnswer) || answer2.equals(userAnswer));
        }
    }

    @Test
    public void testFindByThreadEmptyP() {
        Mockito.when(userAnswerDaoMock.findByThreadIdPaginated(ID,1,10))
                .thenReturn(new Pagination<>(List.of(),1,10,0));

        Pagination<UserAnswer> userAnswer = userAnswerService.findByThreadPaginated(THREAD,1,10);
        Assert.assertTrue(userAnswer.getContent().isEmpty());
    }

    //Everything below this line is deprecated and will be deleted in the near future
    @Test
    @Deprecated
    public void testFindByThread() {
        final String BODY2 = "Testing random body 2";
        final long ID2 = 2L;

        final UserAnswer answer2 = new UserAnswer(ID2, new UserWithoutRoles(ID2,"testing@itba.edu.ar"), ID, BODY2, CREATED_AT);
        answer2.setAttachments(ATTACHMENTS_ID);

        Mockito.when(userAnswerDaoMock.findByThreadId(ID)).thenReturn(List.of(answer, answer2));

        List<UserAnswer> userAnswers = userAnswerService.findByThread(THREAD);

        Assert.assertEquals(2, userAnswers.size());
        for (UserAnswer userAnswer : userAnswers) {
            Assert.assertTrue(answer.equals(userAnswer) || answer2.equals(userAnswer));
        }
    }

    @Test
    @Deprecated
    public void testFindByThreadEmpty() {
        Mockito.when(userAnswerDaoMock.findByThreadId(ID)).thenReturn(
                List.of());

        List<UserAnswer> userAnswer = userAnswerService.findByThread(THREAD);
        Assert.assertTrue(userAnswer.isEmpty());
    }
}
