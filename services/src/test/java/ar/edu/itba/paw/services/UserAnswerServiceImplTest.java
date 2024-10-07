package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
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
import java.util.Locale;
import java.util.Optional;

import ar.edu.itba.paw.models.exceptions.NotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class UserAnswerServiceImplTest {
    private final static long ID = 1L;
    private final static long CORRECT = 1L;
    private final static long ID2 = 2L;

    private final static String EMAIL = "user@itba.edu.ar";

    private final static String BODY = "Testing random body";
    private final static String BODY2 = "Testing random body2";

    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };
    private final static List<byte[]> BYTES_LIST = List.of(BYTES);

    private final static Timestamp CREATED_AT = new Timestamp(0);

    private final static List<Image> ATTACHMENT = List.of(new Image(ID, BYTES));
    private final static List<Long> ATTACHMENTS_ID = ATTACHMENT.stream().map(Image::getId).toList();

    private final static UserWithoutRoles USER = new UserWithoutRoles(ID, EMAIL);
    private final static UserThread THREAD = new UserThread(ID, USER, TITLE, BODY, CREATED_AT, CORRECT);

    private final static UserAnswer answer = new UserAnswer(ID, USER, ID, BODY, CREATED_AT, List.of());
    private final static UserAnswer answer2 = new UserAnswer(ID2, USER, ID, BODY2, CREATED_AT, List.of(), 1, false, 1,
            false);

    @InjectMocks
    private UserAnswerServiceImpl userAnswerService;

    @Mock
    private UserAnswerJdbcDao userAnswerDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @Mock
    private UserThreadService userThreadServiceMock;

    @Mock
    private EmailService emailServiceMock;

    @BeforeClass
    public static void setUp() {
        answer.setAttachments(ATTACHMENTS_ID);
        answer2.setAttachments(ATTACHMENTS_ID);
    }

    @Test
    public void testCreate() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenReturn(answer);
        Mockito.doNothing().when(emailServiceMock).sendReplyNotification(Mockito.eq(THREAD),
                Mockito.any(UserAnswer.class), Mockito.any(Locale.class));

        UserAnswer userAnswer = userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);
        userAnswer.setAttachments(List.of(1L));

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(1, userAnswer.getVotesCount().longValue());
        Assert.assertEquals(answer, userAnswer);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(InvalidEntryException.class);

        userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);
    }

    @Test
    public void testCreateReply() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(answer),
                Mockito.eq(BODY2),
                Mockito.eq(ATTACHMENT))).thenReturn(answer2);
        Mockito.when(userThreadServiceMock.findById(Mockito.eq(ID))).thenReturn(Optional.of(THREAD));
        Mockito.doNothing().when(emailServiceMock).sendReplyNotification(Mockito.eq(THREAD),
                Mockito.any(UserAnswer.class), Mockito.any(Locale.class));

        UserAnswer userAnswer = userAnswerService.create(USER, answer, BODY2, BYTES_LIST);
        userAnswer.setAttachments(List.of(1L));

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(answer2, userAnswer);
        Assert.assertEquals(1, userAnswer.getLevel());
    }

    @Test(expected = NotFoundException.class)
    public void testCreateReplyInvalidUser() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(answer),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(InvalidEntryException.class);

        userAnswerService.create(USER, answer, BODY, BYTES_LIST);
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
}
