package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    private static final User USER = new User(ID, EMAIL);
    private static final List<Roles> roles = List.of(Roles.Type.USER.get());

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserJdbcDao userDaoMock;

    @Mock
    private EmailValidationServiceImpl emailServiceMock;

    @Mock
    private PasswordEncoder encoderMock;

    @BeforeClass
    public static void setup() {
        USER.addRole(roles);
    }

    @Test
    public void testCreate() {
        Mockito.when(encoderMock.encode(Mockito.eq(PASSWORD))).thenReturn(HASHED);
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(HASHED))).thenReturn(USER);
        Mockito.when(emailServiceMock.create(Mockito.eq(USER))).thenReturn(null);

        User user = userService.create(EMAIL, PASSWORD);

        Assert.assertNotNull(user);
        Assert.assertEquals(USER, user);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateEmpty() {
        userService.create("", PASSWORD);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalid() {
        userService.create("fake@gmail.com", PASSWORD);
    }

    @Test(expected = UserExistsException.class)
    public void testCreateDuplicated() {
        Mockito.when(encoderMock.encode(Mockito.eq(PASSWORD))).thenReturn(HASHED);
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(HASHED)))
                .thenThrow(InvalidEntryException.class);

        userService.create(EMAIL, PASSWORD);
    }

    @Test
    public void testFindByEmail() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.of(USER));

        Optional<User> user = userService.findByEmail(EMAIL);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(USER, user.get());
    }

    @Test
    public void testFindByEmailEmpty() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.empty());

        Optional<User> user = userService.findByEmail(EMAIL);

        Assert.assertTrue(user.isEmpty());
    }

    @Test
    public void testFindById() {
        Mockito.when(userDaoMock.findById(Mockito.eq(ID))).thenReturn(Optional.of(USER));

        Optional<User> user = userService.findById(ID);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(USER, user.get());
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(userDaoMock.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<User> user = userService.findById(ID);

        Assert.assertTrue(user.isEmpty());
    }

    @Test
    public void testGetPasswordHash() {
        final String HASH = "ASDJOIasdasd61238209s098dasidie9887987sdujaisuda8576534jkasd";
        Mockito.when(userDaoMock.getPasswordHash(ID)).thenReturn(Optional.of(HASH));

        Optional<String> hash = userService.getPasswordHash(USER);

        Assert.assertTrue(hash.isPresent());
        Assert.assertEquals(HASH, hash.get());
    }
}
