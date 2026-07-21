package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.TagExistsException;
import ar.edu.itba.paw.persistence.TagJpaDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class TagServiceImplTest {
    private static final long ID1 = 1L;
    private static final String TAG_NAME1 = "Testing Tag";
    private static final Tag TAG1 = new Tag(TAG_NAME1);

    private static final String TAG_NAME2 = "Testing Tag2";
    private static final Tag TAG2 = new Tag(TAG_NAME2);

    private static final String TAG_NAME3 = "Testing Tag3";
    private static final Tag TAG3 = new Tag(TAG_NAME3);

    @InjectMocks
    private TagServiceImpl tagService;

    @Mock
    private TagJpaDao tagDaoMock;

    @Test
    public void testGetAll() {
        Mockito.when(tagDaoMock.getAll())
                .thenReturn(List.of(TAG1, TAG2, TAG3));
        List<Tag> tags = tagService.getAll();

        Assert.assertNotNull(tags);
        Assert.assertEquals(3, tags.size());
        Assert.assertTrue(tags.contains(TAG1));
        Assert.assertTrue(tags.contains(TAG2));
        Assert.assertTrue(tags.contains(TAG3));
    }

    @Test
    public void testGetAllEmpty() {
        Mockito.when(tagDaoMock.getAll()).thenReturn(List.of());
        List<Tag> tags = tagService.getAll();

        Assert.assertTrue(tags.isEmpty());
    }

    @Test
    public void testFindById() {
        Mockito.when(tagDaoMock.find(ID1)).thenReturn(TAG1);

        Tag tag = tagService.findById(ID1);

        Assert.assertNotNull(tag);
        Assert.assertEquals(TAG1, tag);
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(tagDaoMock.find(ID1)).thenReturn(null);

        Tag tag = tagService.findById(ID1);

        Assert.assertNull(tag);
    }

    @Test
    public void testFindByName() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(TAG1);
        Tag tag = tagService.findByName(TAG_NAME1);

        Assert.assertNotNull(tag);
        Assert.assertEquals(TAG1, tag);
    }

    @Test
    public void testFindByNameEmpty() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(null);

        Tag tag = tagService.findByName(TAG_NAME1);

        Assert.assertNull(tag);
    }

    @Test
    public void testGetByName() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(TAG1);

        Tag tag = tagService.getByName(TAG_NAME1);

        Assert.assertNotNull(tag);
        Assert.assertEquals(TAG1, tag);
    }

    @Test(expected = NotFoundException.class)
    public void testGetByNameNotFound() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(null);

        tagService.getByName(TAG_NAME1);
    }

    @Test
    public void getTags() {
        Mockito.when(tagDaoMock.getTags(Mockito.eq(List.of(TAG1.getTag(), TAG2.getTag(), TAG3.getTag()))))
                .thenReturn(List.of(TAG1, TAG2, TAG3));
        List<Tag> tags = tagService.getTags(List.of(TAG1.getTag(), TAG2.getTag(), TAG3.getTag()));

        Assert.assertNotNull(tags);
        Assert.assertEquals(3, tags.size());
        Assert.assertTrue(tags.contains(TAG1));
        Assert.assertTrue(tags.contains(TAG2));
        Assert.assertTrue(tags.contains(TAG3));
    }

    @Test
    public void getTagsEmpty() {
        Mockito.when(tagDaoMock.getTags(List.of())).thenReturn(List.of());
        List<Tag> tags = tagService.getTags(List.of());

        Assert.assertTrue(tags.isEmpty());
    }

    @Test
    public void testCreate() {
        Mockito.when(tagDaoMock.create(TAG_NAME1)).thenReturn(TAG1);
        Tag tag = tagService.create(TAG_NAME1);

        Assert.assertNotNull(tag);
        Assert.assertEquals(TAG1, tag);
    }

    @Test(expected = TagExistsException.class)
    public void testInvalidCreate() {
        Mockito.doThrow(InvalidEntryException.class).when(tagDaoMock).create(TAG_NAME1);

        tagService.create(TAG_NAME1);
    }
}
