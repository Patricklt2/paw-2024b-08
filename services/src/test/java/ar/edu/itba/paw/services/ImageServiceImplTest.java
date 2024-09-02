package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.ImageDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class ImageServiceImplTest {
    private static final long ID = 1L;
    private static final byte[] BYTES = { (byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x40};

    private static final Image IMG = new Image(ID, BYTES);

    @InjectMocks
    private ImageServiceImpl imageService;

    @Mock
    private ImageDao imageDaoMock;

    @Test
    public void testCreate(){
        Mockito.when(imageDaoMock.create(Mockito.eq(BYTES))).thenReturn(IMG);
        Image img = imageService.create(BYTES);

        Assert.assertNotNull(img);
        Assert.assertEquals(IMG, img);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateInvalid(){
        imageService.create(new byte[] {(byte) 0x40});
    }

    @Test
    public void testFindById(){
        Mockito.when(imageDaoMock.findById(Mockito.eq(ID))).thenReturn(Optional.of(IMG));
        Optional<Image> img = imageService.findById(ID);

        Assert.assertTrue(img.isPresent());
        Assert.assertEquals(IMG, img.get());
    }

    @Test
    public void testDelete(){
        imageService.delete(ID);
    }

    @Test(expected = NotFoundException.class)
    public void testDeleteNotFound(){
        Mockito.doThrow(NotFoundException.class).when(imageDaoMock).delete(ID);
        imageService.delete(ID);
    }
}
