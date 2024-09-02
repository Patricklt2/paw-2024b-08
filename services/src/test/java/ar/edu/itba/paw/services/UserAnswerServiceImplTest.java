package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.persistence.UserAnswerJdbcDao;

import org.junit.Assert;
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
    private final static long ID2 = 2L;
    private final static long CORRECT = 1L;

    private final static String EMAIL1 = "user@itba.edu.ar";

    private final static String BODY = "Testing random body";
    private final static String BODY2 = "Testing random body 2";

    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = {(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
                                        (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47};
    private final static List<byte[]> BYTES_LIST = List.of(BYTES);

    private final static Timestamp CREATED_AT = new Timestamp(System.currentTimeMillis());

    private final static List<Image> ATTACHMENT = List.of( new Image(ID, BYTES));
    private final static User USER = new User(ID,EMAIL1);
    private final static UserThread THREAD = new UserThread(ID, ID, TITLE, BODY, CREATED_AT, CORRECT);

    @InjectMocks
    private UserAnswerServiceImpl userAnswerService;

    @Mock
    private UserAnswerJdbcDao userAnswerDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @Test
    public void testCreate(){
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenReturn(new UserAnswer(ID, ID, ID, BODY, CREATED_AT));

        UserAnswer userAnswer = userAnswerService.create(THREAD, USER, BODY, BYTES_LIST);
        userAnswer.setAttachments(List.of(1L));

        Assert.assertNotNull(userAnswer);
        Assert.assertEquals(USER.getId().longValue(), userAnswer.getUserId());
        Assert.assertEquals(THREAD.getId(), userAnswer.getThreadId());
        Assert.assertEquals(BODY, userAnswer.getBody());
        Assert.assertEquals(ATTACHMENT.getFirst().getId(), userAnswer.getAttachments().getFirst());
    }

    @Test
    public void testCreateDuplicated(){
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(new Image(ID, BYTES));
        Mockito.when(userAnswerDaoMock.create(Mockito.eq(USER),
                Mockito.eq(THREAD),
                Mockito.eq(BODY),
                Mockito.eq(ATTACHMENT))).thenThrow(UserAlreadyRepliedException.class);

        UserAlreadyRepliedException error = Assert.assertThrows(UserAlreadyRepliedException.class, () ->
                userAnswerService.create(THREAD, USER, BODY, BYTES_LIST));

        Assert.assertNotNull(error);
    }

    @Test
    public void testFindById(){
        Mockito.when(userAnswerDaoMock.findById(ID)).thenReturn(
                Optional.of(new UserAnswer(ID, ID, ID, BODY, CREATED_AT)));

        Optional<UserAnswer> userAnswer = userAnswerService.findById(ID);

        Assert.assertTrue(userAnswer.isPresent());

        Assert.assertEquals(USER.getId().longValue(), userAnswer.get().getUserId());
        Assert.assertEquals(THREAD.getId(), userAnswer.get().getThreadId());
        Assert.assertEquals(BODY, userAnswer.get().getBody());
        Assert.assertThrows(IllegalStateException.class, () -> userAnswer.get().getAttachments());
    }

    @Test
    public void testFindByIdEmpty(){
        Mockito.when(userAnswerDaoMock.findById(ID)).thenReturn(
                Optional.empty());

        Optional<UserAnswer> userAnswer = userAnswerService.findById(ID);
        Assert.assertTrue(userAnswer.isEmpty());
    }

    @Test
    public void testFindByThread(){
        Mockito.when(userAnswerDaoMock.findByThreadId(ID)).thenReturn(
                List.of(new UserAnswer(ID, ID, ID, BODY, CREATED_AT), new UserAnswer(ID2, ID2, ID, BODY2, CREATED_AT)));

        List<UserAnswer> userAnswers = userAnswerService.findByThread(THREAD);

        Assert.assertEquals(2, userAnswers.size());

        for (UserAnswer userAnswer : userAnswers) {
            Assert.assertEquals(THREAD.getId(), userAnswer.getThreadId());
            Assert.assertTrue(userAnswer.equals(new UserAnswer(ID, ID, ID, BODY, CREATED_AT)) ||
                    userAnswer.equals(new UserAnswer(ID2, ID2, ID, BODY2, CREATED_AT)));
        }
    }

    @Test
    public void testFindByThreadEmpty(){
        Mockito.when(userAnswerDaoMock.findByThreadId(ID)).thenReturn(
                List.of());

        List<UserAnswer> userAnswer = userAnswerService.findByThread(THREAD);
        Assert.assertTrue(userAnswer.isEmpty());
    }
}
