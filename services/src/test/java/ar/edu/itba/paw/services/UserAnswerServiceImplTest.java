package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerJdbcDao;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import ar.edu.itba.paw.models.exceptions.NotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class UserAnswerServiceImplTest {
    private final static long ID = 1L;

    private final static String EMAIL = "user@itba.edu.ar";

    private final static String BODY = "Testing random body";
    private final static String BODY2 = "Testing random body2";

    private final static String TITLE = "Testing UserThread";
    private final static String TITLE2 = "Testing Community";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };
    private final static List<byte[]> BYTES_LIST = List.of(BYTES);
    private final static Image IMAGE = new Image(BYTES);

    private final static List<Image> ATTACHMENT = List.of(IMAGE);
    private final static Set<Image> ATTACHMENT_SET = Set.of(IMAGE);

    private final static User USER = new User(EMAIL, "pswd", Set.of());

    private final static Community COMMUNITY = new Community(USER, IMAGE, TITLE2, Set.of(), BODY);
    private final static UserThread THREAD = new UserThread(USER, TITLE, BODY, Set.of(), Set.of(), COMMUNITY);

    private final static UserAnswer answer = new UserAnswer(USER, THREAD, BODY, ATTACHMENT_SET);
    private final static UserAnswer answer2 = new UserAnswer(USER, answer, BODY2, ATTACHMENT_SET);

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

    @Test
    public void testCreate() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMAGE);
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenReturn(answer);
        Mockito.doAnswer(i -> {
            return answer.addUpvote(USER);
        }).when(userAnswerDaoMock).upvote(Mockito.eq(USER), Mockito.eq(answer));
        Mockito.doNothing().when(emailServiceMock).sendReplyNotification(Mockito.eq(THREAD),
                Mockito.any(UserAnswer.class), Mockito.any(Locale.class));

        UserAnswer userAnswer = userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(1, userAnswer.getVotesCount().longValue());
        Assert.assertEquals(answer, userAnswer);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMAGE);
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(InvalidEntryException.class);

        userAnswerService.create(USER, THREAD, BODY, BYTES_LIST);
    }

    @Test
    public void testCreateReply() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMAGE);
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(answer),
                Mockito.eq(BODY2),
                Mockito.eq(ATTACHMENT))).thenReturn(answer2);
        Mockito.when(userThreadServiceMock.findById(Mockito.eq(ID))).thenReturn(THREAD);
        Mockito.doAnswer(i -> {
            return answer.addUpvote(USER);
        }).when(userAnswerDaoMock).upvote(Mockito.eq(USER), Mockito.eq(answer));
        Mockito.doNothing().when(emailServiceMock).sendReplyNotification(Mockito.eq(THREAD),
                Mockito.any(UserAnswer.class), Mockito.any(Locale.class));

        UserAnswer userAnswer = userAnswerService.create(USER, answer, BODY2, BYTES_LIST);

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(answer2, userAnswer);
        Assert.assertEquals(1, userAnswer.getLevel());
    }

    @Test(expected = NotFoundException.class)
    public void testCreateReplyInvalidUser() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMAGE);
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(answer),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(InvalidEntryException.class);

        userAnswerService.create(USER, answer, BODY, BYTES_LIST);
    }

    @Test
    public void testFindById() {
        Mockito.when(userAnswerDaoMock.find(ID)).thenReturn(answer);

        UserAnswer maybeAnswer = userAnswerService.findById(ID);

        Assert.assertNotNull(maybeAnswer);
        Assert.assertEquals(answer, maybeAnswer);
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(userAnswerDaoMock.find(ID)).thenReturn(null);

        UserAnswer userAnswer = userAnswerService.findById(ID);
        Assert.assertNull(userAnswer);
    }

    @Test
    public void testHide() {
        userAnswerService.hideAnswer(answer);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHideInvalid() {
        Mockito.doThrow(IllegalArgumentException.class).when(userAnswerDaoMock).hideAnswer(answer);

        userAnswerService.hideAnswer(answer);
    }
}
