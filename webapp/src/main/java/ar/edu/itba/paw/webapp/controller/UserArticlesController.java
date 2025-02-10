package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.dto.input.UserArticleDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserArticleDto;

@Component
@Path("articles")
public class UserArticlesController {
    @Autowired
    private UserArticleService as;

    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response get(@PathParam("id") long id) {
        final UserArticle article = as.find(id);

        if (article == null) {
            throw new NotFoundException("Article not found");
        }

        return Response.ok(new JsonUserArticleDto(article, uriInfo)).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response create(@BeanParam @Valid UserArticleDto form) {
        final UserArticle article = as.create(
                // TODO: Find out who the hell is the user
                us.findById(4),
                form.getTitle(),
                form.getBody(),
                form.getTags(),
                List.of(),
                form.getCommunity());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(article.getId().toString()).build();

        return Response.created(uri).entity(article.getId().toString()).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        final UserArticle article = as.find(id);

        if (article == null || article.isHidden()) {
            throw new NotFoundException("Article not found");
        }

        as.hide(article);

        return Response.noContent().build();
    }
}
