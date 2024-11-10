package ar.edu.itba.paw.services;

import java.util.Set;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    private static final String TITLE = "testing";
    private static final String BODY = "testing BODY";

    private static final byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x40 };

    private static final Image IMG = new Image(BYTES);

    private static final User USER = new User(EMAIL, HASHED, Set.of(Roles.Type.USER.get()));

    private final static Community COMMUNITY = new Community(USER, IMG, TITLE, Set.of(), BODY);

    private final static Roles ROLES_USER = Roles.Type.USER.get();
    private final static Roles ROLES_ADMIN = Roles.Type.ADMIN.get();
    private final static Roles ROLES_BLOCKED = Roles.Type.BLOCKED.get();

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserJdbcDao userDaoMock;

    @Mock
    private EmailValidationServiceImpl emailServiceMock;

    @Mock
    private PasswordEncoder encoderMock;

    @Mock
    private ImageService imageServiceMock;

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

    @Test
    public void testSetProfilePicture() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        userService.setUserPicture(USER, BYTES);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetProfilePictureInvalid() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).setUserPicture(USER, IMG);

        userService.setUserPicture(USER, BYTES);
    }

    @Test
    public void testSetPreferredLanguage() {
        userService.setPreferredLanguage(USER, LANG.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetPreferredLanguageInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).setPreferredLanguage(USER, LANG);

        userService.setPreferredLanguage(USER, LANG.toString());
    }

    @Test
    public void testUnfollowCommunity() {
        userService.unfollowCommunity(USER, COMMUNITY);
    }

    @Test(expected = NotFoundException.class)
    public void testUnfollowCommunityInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).removeUserCommunity(USER, COMMUNITY);

        userService.unfollowCommunity(USER, COMMUNITY);
    }

    @Test
    public void testFollowCommunity() {
        userService.followCommunity(USER, COMMUNITY);
    }

    @Test(expected = NotFoundException.class)
    public void testFollowCommunityInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).setUserCommunity(USER, COMMUNITY);

        userService.followCommunity(USER, COMMUNITY);
    }


    @Test
    public void testBlock() {
        userService.blockUser(USER);
    }

    @Test(expected = NotFoundException.class)
    public void testBlockInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).setUserRole(USER, ROLES_BLOCKED);

        userService.blockUser(USER);
    }


    @Test
    public void testUnblock() {
        userService.unblockUser(USER);
    }

    @Test(expected = NotFoundException.class)
    public void testUnblockInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).removeUserRole(USER, ROLES_BLOCKED);

        userService.unblockUser(USER);
    }


    @Test
    public void testMakeAdmin() {
        userService.makeAdmin(USER);
    }

    @Test(expected = NotFoundException.class)
    public void testMakeAdminInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).setUserRole(USER, ROLES_ADMIN);

        userService.makeAdmin(USER);
    }


    @Test
    public void testRemoveAdmin() {
        userService.removeAdmin(USER);
    }

    @Test(expected = NotFoundException.class)
    public void testRemoveAdminInvalid() {
        Mockito.doThrow(InvalidEntryException.class).when(userDaoMock).removeUserRole(USER, ROLES_ADMIN);

        userService.removeAdmin(USER);
    }
}
