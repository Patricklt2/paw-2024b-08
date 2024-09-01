package ar.edu.itba.paw.services;

import java.util.Optional;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.persistence.UserJdbcDao;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {
    private static final long ID = 1L;
    private static final String EMAIL = "user@itba.edu.ar";
    private static final String USERNAME = "user";
    private static final String PASSWORD = "123";

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserJdbcDao userDaoMock;

    @Test
    public void testCreate() {
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(PASSWORD))).thenReturn(new User(ID, EMAIL));

        User user = userService.create(EMAIL, PASSWORD);

        Assert.assertNotNull(user);
        Assert.assertEquals(EMAIL, user.getEmail());
    }

    @Test
    public void testCreateDuplicated() {
        Mockito.when(userDaoMock.create(Mockito.eq(EMAIL), Mockito.eq(PASSWORD))).thenThrow(UserExistsException.class);

        UserExistsException error = Assert.assertThrows(UserExistsException.class, () -> {
            userService.create(EMAIL, PASSWORD);
        });

        Assert.assertNotNull(error);
    }

    @Test
    public void testFindByEmail() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.of(new User(ID, EMAIL)));

        Optional<User> user = userService.findByEmail(EMAIL);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EMAIL, user.get().getEmail());
    }

    @Test
    public void testFindByEmailEmpty() {
        Mockito.when(userDaoMock.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.empty());

        Optional<User> user = userService.findByEmail(EMAIL);

        Assert.assertTrue(user.isEmpty());
    }

    @Test
    public void testFindById() {
        Mockito.when(userDaoMock.findById(Mockito.eq(ID))).thenReturn(Optional.of(new User(ID, EMAIL)));

        Optional<User> user = userService.findById(ID);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(ID, user.get().getId().longValue());
        Assert.assertEquals(USERNAME, user.get().getUsername());
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(userDaoMock.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<User> user = userService.findById(ID);

        Assert.assertTrue(user.isEmpty());
    }
}
