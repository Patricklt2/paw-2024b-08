package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.CommunityJpaDao;
import ar.edu.itba.paw.persistence.ImageJpaDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Set;

@RunWith(MockitoJUnitRunner.class)
public class CommunityServiceImplTest {
    private final static long ID = 1L;

    private final static String EMAIL = "user@itba.edu.ar";
    private final static String BODY = "Testing random body";
    private final static String TITLE = "Testing UserThread";

    private final static byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47,
            (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47 };

    private final static Image IMG = new Image(BYTES);

    private final static List<byte[]> BYTES_LIST = List.of(BYTES);
    private final static List<Image> ATTACHMENT = List.of(IMG);
    private final static Set<Image> ATTACHMENTS_SET = Set.of(IMG);

    private final static Tag TAG = new Tag("Logica");
    private final static List<Tag> TAGS = List.of(TAG);
    private final static Set<Tag> TAGS_SET = Set.of(TAG);

    private final static User USER = new User(EMAIL, "pswd", Set.of());

    private final static Community COMMUNITY = new Community(USER, IMG, TITLE, Set.of(), BODY);

    @InjectMocks
    private CommunityServiceImpl communityService;

    @Mock
    private CommunityJpaDao communityJdbcDaoMock;

    @Mock
    private ImageService imageServiceMock;

    @Mock
    private TagService tagServiceMock;

    @Test
    public void testCreate() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(TAGS);
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityJdbcDaoMock.create(USER, TITLE, IMG, TAGS, BODY))
                .thenReturn(COMMUNITY);

        Community community = communityService.create(USER, TITLE, BYTES, tags, BODY);

        Assert.assertEquals(COMMUNITY, community);
    }

    @Test(expected = NotFoundException.class)
    public void testCreateInvalidUser() {
        final List<String> tags = List.of(TAG.getTag());
        Mockito.when(tagServiceMock.getTags(tags)).thenReturn(List.of(TAG));
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Mockito.when(communityJdbcDaoMock.create(USER, TITLE, IMG, TAGS, BODY))
                .thenThrow(InvalidEntryException.class);

        communityService.create(USER, TITLE, BYTES, tags, BODY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalidTag() {
        final List<String> tags = List.of("AAA");
        Mockito.when(tagServiceMock.getTags(Mockito.eq(tags))).thenReturn(List.of());

        communityService.create(USER, TITLE, BYTES, tags, BODY);
    }

    @Test
    public void testFindByName() {
        Mockito.when(communityJdbcDaoMock.findByName(TITLE)).thenReturn(COMMUNITY);

        Community community = communityService.findByName(TITLE);

        Assert.assertNotNull(community);
        Assert.assertEquals(COMMUNITY, community);
    }

    @Test
    public void testSetCommunityPicture() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);

        communityService.setCommunityPicture(COMMUNITY, BYTES);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetCommunityPictureInvalid() {
        Mockito.when(imageServiceMock.create(Mockito.eq(BYTES))).thenReturn(IMG);

        Mockito.doThrow(IllegalArgumentException.class).when(communityJdbcDaoMock).setCommunityPicture(COMMUNITY, IMG);

        communityService.setCommunityPicture(COMMUNITY, BYTES);
    }

    @Test
    public void testOpen() {
        communityService.openCommunity(COMMUNITY);
    }

    @Test
    public void testClose() {
        communityService.closeCommunity(COMMUNITY);
    }

    @Test
    public void testDelete() {
        communityService.deleteCommunity(COMMUNITY);
    }
}
