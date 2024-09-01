package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.TagJdbcDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class TagServiceImplTest {
    private static final long ID = 1L;
    private static final String TAG = "Testing Tag";

    private static final long ID2 = 2L;
    private static final String TAG2 = "Testing Tag2";

    private static final long ID3 = 3L;
    private static final String TAG3 = "Testing Tag3";

    @InjectMocks
    private TagServiceImpl tagService;

    @Mock
    private TagJdbcDao tagDaoMock;

    @Test
    public void testGetAll(){
        Mockito.when(tagDaoMock.getAll()).thenReturn(List.of(new Tag(ID, TAG), new Tag(ID2, TAG2), new Tag(ID3, TAG3)));
        List<Tag> tags = tagService.getAll();

        Assert.assertNotNull(tags);
        Assert.assertEquals(3, tags.size());

        for (Tag tag : tags) {
            Assert.assertNotNull(tag);
            Assert.assertTrue(
                    (ID == (tag.getId()) && TAG.equals(tag.getTag())) ||
                            (ID2 == (tag.getId()) && TAG2.equals(tag.getTag())) ||
                            (ID3 == (tag.getId()) && TAG3.equals(tag.getTag())));
        }
    }

    @Test
    public void testGetAllEmpty(){
        Mockito.when(tagDaoMock.getAll()).thenReturn(List.of());
        List<Tag> tags = tagService.getAll();

        Assert.assertTrue(tags.isEmpty());
    }

    @Test
    public void testFindById(){
        Mockito.when(tagDaoMock.findById(ID)).thenReturn(Optional.of(new Tag(ID, TAG)));
        Optional<Tag> tag = tagService.findById(ID);

        Assert.assertTrue(tag.isPresent());
        Assert.assertEquals(ID, tag.get().getId().longValue());
        Assert.assertEquals(TAG, tag.get().getTag());
    }

    @Test
    public void testFindByIdEmpty(){
        Mockito.when(tagDaoMock.findById(ID)).thenReturn(Optional.empty());

        Optional<Tag> tag = tagService.findById(ID);

        Assert.assertTrue(tag.isEmpty());
    }

    @Test
    public void testFindByName(){
        Mockito.when(tagDaoMock.findByName(TAG)).thenReturn(Optional.of(new Tag(ID, TAG)));
        Optional<Tag> tag = tagService.findByName(TAG);

        Assert.assertTrue(tag.isPresent());
        Assert.assertEquals(ID, tag.get().getId().longValue());
        Assert.assertEquals(TAG, tag.get().getTag());
    }

    @Test
    public void testFindByNameEmpty(){
        Mockito.when(tagDaoMock.findByName(TAG)).thenReturn(Optional.empty());

        Optional<Tag> tag = tagService.findByName(TAG);

        Assert.assertTrue(tag.isEmpty());
    }
}