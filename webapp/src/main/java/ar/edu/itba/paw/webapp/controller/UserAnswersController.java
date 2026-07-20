package ar.edu.itba.paw.webapp.controller;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.input.UserAnswerDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserAnswerDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserAnswerMetaDto;

@Component
@Path("answers")
public class UserAnswersController {
    @Autowired
    private UserService us;

    @Autowired
    private UserAnswerService as;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(JsonUserAnswerDto.LIST_TYPE)
    public Response list(
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("0") @Min(0) @QueryParam("thread") final long threadId,
            @DefaultValue("0") @Min(0) @QueryParam("answer") final long answerId,
            @DefaultValue("_") @QueryParam("order") final String order) {
        final var answers = as.listReplies(threadId, answerId, page.getStart(), page.getLimit(), order);

        return PaginatedResponse.ok(JsonUserAnswerDto.page(answers, uriInfo), answers, uriInfo).build();
    }

    @GET
    @Path("/{id}")
    @Produces(JsonUserAnswerDto.TYPE)
    public Response get(@Context Request req, @PathParam("id") long id) {
        final var answer = as.getVisibleById(id);

        final var tag = new EntityTag(String.valueOf(answer.getVersion()));
        final var res = req.evaluatePreconditions(tag);

        if (res != null) {
            return res.cacheControl(new Cache().hour()).build();
        }

        return Response.ok(new JsonUserAnswerDto(answer, uriInfo))
                .cacheControl(new Cache().hour())
                .tag(tag)
                .build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(JsonUserAnswerDto.TYPE)
    public Response create(@BeanParam @Valid UserAnswerDto form) {
        final UserAnswer reply = form.getType().equals("thread")
                ? as.createReplyToThread(us.getCurrentUser(), form.getId(), form.getBody(), List.of())
                : as.createReplyToAnswer(us.getCurrentUser(), form.getId(), form.getBody(), List.of());

        final var uri = uriInfo.getAbsolutePathBuilder().path(reply.getId().toString()).build();
        return Response.created(uri).entity(new JsonUserAnswerDto(reply, uriInfo)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        final var answer = as.getVisibleById(id);

        as.hideAnswer(answer);

        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/metadata")
    @Produces(JsonUserAnswerMetaDto.TYPE)
    public Response meta(@PathParam("id") long id) {
        final var answer = as.getVisibleById(id);

        return Response.ok(new JsonUserAnswerMetaDto(answer)).cacheControl(new Cache().metadata()).build();
    }

    @GET
    @Path("/{id}/upvote")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response getUpvote(
            @QueryParam("username") String username,
            @PathParam("id") long id) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var answer = as.getVisibleById(id);

        if (answer == null)
            throw new NotFoundException("answer");

        if (as.hasVoted(answer, user)) {
            return Response.noContent().build();
        } else {
            // Not an error per se, so don't throw with NotFoundException
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @PUT
    @Path("/{id}/upvote")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response upvote(
            @QueryParam("username") String username,
            @PathParam("id") long id) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var answer = as.getVisibleById(id);

        if (answer == null)
            throw new NotFoundException("answer");

        as.setUpvoted(user, answer, true);

        return Response.created(uriInfo.getRequestUri()).build();
    }

    @DELETE
    @Path("/{id}/upvote")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response removeUpvote(
            @QueryParam("username") String username,
            @PathParam("id") long id) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var answer = as.getVisibleById(id);

        if (answer == null)
            throw new NotFoundException("answer");

        as.setUpvoted(user, answer, false);

        return Response.noContent().build();
    }
}
