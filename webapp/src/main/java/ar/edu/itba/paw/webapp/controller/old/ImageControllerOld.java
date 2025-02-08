package ar.edu.itba.paw.webapp.controller.old;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.ImageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ImageControllerOld {
    private final ImageService is;

    @Autowired
    public ImageControllerOld(final ImageService is) {
        this.is = is;
    }

    @RequestMapping(path = "/api/images/{id:\\d+}", produces = MediaType.IMAGE_JPEG_VALUE)
    public @ResponseBody byte[] get(@PathVariable long id) {
        final Image image = is.findById(id);

        if (image == null) {
            throw new NotFoundException("Image", null);
        }

        return image.getContent();
    }
}
