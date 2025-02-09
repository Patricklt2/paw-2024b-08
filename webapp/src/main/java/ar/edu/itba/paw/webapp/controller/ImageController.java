package ar.edu.itba.paw.webapp.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.ImageService;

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
            throw new NotFoundException("Image not found");
        }

        return Response.ok(image.getContent()).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response createImage(@FormDataParam("image") InputStream file) {
        try {
            final Image image = imageService.create(file.readAllBytes());
            final URI uri = uriInfo.getAbsolutePathBuilder().path(image.getId().toString()).build();
            return Response.created(uri).build();
        } catch (IOException e) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }
}
