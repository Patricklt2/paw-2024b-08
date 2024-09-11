package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.TagJdbcDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class TagServiceImplTest {
    private static final long ID1 = 1L;
    private static final String TAG_NAME1 = "Testing Tag";
    private static final Tag TAG1 = new Tag(ID1, TAG_NAME1);

    private static final long ID2 = 2L;
    private static final String TAG_NAME2 = "Testing Tag2";
    private static final Tag TAG2 = new Tag(ID2, TAG_NAME2);

    private static final long ID3 = 3L;
    private static final String TAG_NAME3 = "Testing Tag3";
    private static final Tag TAG3 = new Tag(ID3, TAG_NAME3);

    @InjectMocks
    private TagServiceImpl tagService;

    @Mock
    private TagJdbcDao tagDaoMock;

    @Test
    public void testGetAllP(){
        Mockito.when(tagDaoMock.getAllPaginated(1,10)).thenReturn(new Pagination<>(List.of(TAG1, TAG2, TAG3),1,10,3));
        Pagination<Tag> pTags = tagService.getAllPaginated(1,10);
        List<Tag> tags = pTags.getContent();

        Assert.assertNotNull(tags);
        Assert.assertEquals(3, tags.size());
        Assert.assertTrue(tags.contains(TAG1));
        Assert.assertTrue(tags.contains(TAG2));
        Assert.assertTrue(tags.contains(TAG3));
    }

    @Test
    public void testGetAllEmptyP() {
        Mockito.when(tagDaoMock.getAllPaginated(1,10)).thenReturn(new Pagination<>(List.of(),1,10,0));
        Pagination<Tag> tags = tagService.getAllPaginated(1,10);

        Assert.assertTrue(tags.getContent().isEmpty());
    }

    @Test
    public void testFindById() {
        Mockito.when(tagDaoMock.findById(ID1)).thenReturn(Optional.of(TAG1));
        Optional<Tag> tag = tagService.findById(ID1);

        Assert.assertTrue(tag.isPresent());
        Assert.assertEquals(TAG1, tag.get());
    }

    @Test
    public void testFindByIdEmpty() {
        Mockito.when(tagDaoMock.findById(ID1)).thenReturn(Optional.empty());

        Optional<Tag> tag = tagService.findById(ID1);

        Assert.assertTrue(tag.isEmpty());
    }

    @Test
    public void testFindByName() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(Optional.of(TAG1));
        Optional<Tag> tag = tagService.findByName(TAG_NAME1);

        Assert.assertTrue(tag.isPresent());
        Assert.assertEquals(TAG1, tag.get());
    }

    @Test
    public void testFindByNameEmpty() {
        Mockito.when(tagDaoMock.findByName(TAG_NAME1)).thenReturn(Optional.empty());

        Optional<Tag> tag = tagService.findByName(TAG_NAME1);

        Assert.assertTrue(tag.isEmpty());
    }

    //Everything below this line is deprecated and will be deleted in the near future
    @Test
    @Deprecated
    public void testGetAll() {
        Mockito.when(tagDaoMock.getAll()).thenReturn(List.of(TAG1, TAG2, TAG3));
        List<Tag> tags = tagService.getAll();

        Assert.assertNotNull(tags);
        Assert.assertEquals(3, tags.size());
        Assert.assertTrue(tags.contains(TAG1));
        Assert.assertTrue(tags.contains(TAG2));
        Assert.assertTrue(tags.contains(TAG3));
    }

    @Test
    @Deprecated
    public void testGetAllEmpty() {
        Mockito.when(tagDaoMock.getAll()).thenReturn(List.of());
        List<Tag> tags = tagService.getAll();

        Assert.assertTrue(tags.isEmpty());
    }
}