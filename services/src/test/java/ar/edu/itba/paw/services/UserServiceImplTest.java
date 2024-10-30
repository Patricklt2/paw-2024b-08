package ar.edu.itba.paw.services;

import java.util.Set;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import ar.edu.itba.paw.models.Languages;
import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.persistence.UserJdbcDao;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {
    private static final long ID = 1L;
    private static final String EMAIL = "user@itba.edu.ar";
    private static final String PASSWORD = "123";
    private static final String HASHED = "321";
    private static final Languages LANG = Languages.Type.EN.get();

    private static final User USER = new User(EMAIL, HASHED, Set.of(Roles.Type.USER.get()));

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserJdbcDao userDaoMock;

    @Mock
    private EmailValidationServiceImpl emailServiceMock;

    @Mock
    private PasswordEncoder encoderMock;

    @Test
    public void testCreate() {
        Mockito.when(encoderMock.encode(Mockito.eq(PASSWORD))).thenReturn(HASHED);
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(HASHED), Mockito.eq(LANG))).thenReturn(USER);
        Mockito.when(emailServiceMock.create(Mockito.eq(USER))).thenReturn(null);

        User user = userService.create(EMAIL, PASSWORD, LANG);

        Assert.assertNotNull(user);
        Assert.assertEquals(USER, user);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateEmpty() {
        userService.create("", PASSWORD, LANG);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalid() {
        userService.create("fake@gmail.com", PASSWORD, LANG);
    }

    @Test(expected = UserExistsException.class)
    public void testCreateDuplicated() {
        Mockito.when(encoderMock.encode(Mockito.eq(PASSWORD))).thenReturn(HASHED);
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(HASHED), Mockito.eq(LANG)))
                .thenThrow(InvalidEntryException.class);

        userService.create(EMAIL, PASSWORD, LANG);
    }

    @Test
    public void testFindByEmail() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(USER);

        User user = userService.findByEmail(EMAIL);

        Assert.assertNotNull(user);
        Assert.assertEquals(USER, user);
    }

    @Test
    public void testFindByEmailEmpty() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(null);

        User user = userService.findByEmail(EMAIL);

        Assert.assertNull(user);
    }

    @Test
    public void testFindById() {
        Mockito.when(userDaoMock.find(Mockito.eq(ID))).thenReturn(USER);

        User user = userService.findById(ID);

        Assert.assertNotNull(user);
        Assert.assertEquals(USER, user);
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(userDaoMock.find(Mockito.eq(ID))).thenReturn(null);

        User user = userService.findById(ID);

        Assert.assertNull(user);
    }

    @Test
    public void testGetPasswordHash() {
        String hash = userService.getPasswordHash(USER);

        Assert.assertNotNull(hash);
        Assert.assertEquals(HASHED, hash);
    }
}
