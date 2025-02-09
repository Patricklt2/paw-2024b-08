package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.services.ImageService;
import ar.edu.itba.paw.webapp.dto.ImageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import org.springframework.http.MediaType;
import javax.ws.rs.core.Context;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;

@Path("images")
@Component
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{id}")
    @Produces(MediaType.IMAGE_JPEG_VALUE)
    public Response getImage(@PathParam("id") long id) {
        final Image image = imageService.findById(id);

        if (image == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(image.getContent()).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response createImage(@Valid ImageDto imageDto) {
        final Image image = imageService.create(imageDto.getAttachmentsBytes());
        final URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(image.getId())).build();

        return Response.created(uri).build();
    }
}
