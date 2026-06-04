package ar.edu.itba.paw.webapp.controller;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.util.Date;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.ImageService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.dto.input.ImageDto;

@Component
@Path("images")
public class ImagesController {
    @Autowired
    private ImageService imageService;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{id}")
    @Produces(MediaType.IMAGE_JPEG_VALUE)
    public Response getImage(
            @HeaderParam("If-Modified-Since") final String modified,
            @PathParam("id") final long id,
            @DefaultValue("") @QueryParam("s") final String size) {
        final Image image = imageService.findById(id);

        if (image == null) {
            throw new NotFoundException("Image not found");
        }

        // Hopefully this fixes the heap overflow
        if (modified != null) {
            return Response.notModified().build();
        }

        byte[] bytes = image.getContent();
        if (size.equals("smol")) {
            bytes = imageService.downscale(bytes);
        }

        // Any value in lastModified will do, as long as it's not null
        return Response.ok(new ByteArrayInputStream(bytes))
                .lastModified(new Date())
                .cacheControl(new Cache().day())
                .build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response createImage(@BeanParam @Valid ImageDto file) {
        final Image image = imageService.create(file.getImage());
        file.close();

        final URI uri = uriInfo.getAbsolutePathBuilder().path(image.getId().toString()).build();
        return Response.created(uri).build();
    }
}
