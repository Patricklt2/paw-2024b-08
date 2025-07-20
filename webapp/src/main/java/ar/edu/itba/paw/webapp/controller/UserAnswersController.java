package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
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

import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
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
    private UserThreadService ts;

    @Autowired
    private UserAnswerService as;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    public Response list(
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("0") @QueryParam("thread") final long threadId,
            @DefaultValue("0") @QueryParam("answer") final long answerId,
            @DefaultValue("_") @QueryParam("order") final String order) {
        if ((threadId <= 0 && answerId <= 0) || threadId == answerId /* 0 == 0 */) {
            throw new IllegalArgumentException("Thread and answer IDs cannot be both set or both missing.");
        }

        // Sometimes math is cool
        final long id = threadId + answerId;

        if (answerId != 0) {
            final UserAnswer answer = as.findById(id);

            if (answer == null || answer.isHidden()) {
                throw new NotFoundException("Answer");
            }

            final Pagination<UserAnswer> answers = as.findByAnswerPaginated(answer, page.getStart(), page.getLimit());
            return PaginatedResponse.ok(answers, JsonUserAnswerDto.Paged::new, uriInfo).build();
        }

        final UserThread thread = ts.findById(id);

        if (thread == null || thread.isHidden()) {
            throw new NotFoundException("Thread");
        }

        final Pagination<UserAnswer> answers = switch (order) {
            case "newer" -> as.findByThreadPaginatedCreatedAtDesc(thread, page.getStart(), page.getLimit());
            case "older" -> as.findByThreadPaginatedCreatedAtAsc(thread, page.getStart(), page.getLimit());
            case "least_votes" -> as.findByThreadPaginatedVotesAsc(thread, page.getStart(), page.getLimit());
            default -> as.findByThreadPaginatedVotesDesc(thread, page.getStart(), page.getLimit());
        };

        return PaginatedResponse.ok(answers, JsonUserAnswerDto.Paged::new, uriInfo).build();
    }

    @GET
    @Path("/{id}")
    public Response get(@Context Request req, @PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        final EntityTag tag = new EntityTag(String.valueOf(answer.getVersion()));
        final Response.ResponseBuilder res = req.evaluatePreconditions(tag);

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
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response create(@BeanParam @Valid UserAnswerDto form) {
        final UserThread thread = ts.findById(form.getThread());

        if (thread == null || thread.isHidden()) {
            throw new NotFoundException("Thread");
        }

        final UserAnswer answer = as.create(us.getCurrentUser(), thread, form.getBody(), List.of());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(answer.getId().toString()).build();

        return Response.created(uri).entity(answer.getId()).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        as.hideAnswer(answer);

        return Response.noContent().build();
    }

    @POST
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response reply(
            @PathParam("id") long id,
            @NotBlank @Size(max = 256, message = "{javax.validation.constraints.Size.max}") @FormDataParam("body") String body) {
        final UserAnswer answer = as.findById(id);

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        final UserAnswer reply = as.create(us.getCurrentUser(), answer, body, List.of());

        final URI uri = uriInfo.getBaseUriBuilder().path("answers").path(reply.getId().toString()).build();

        return Response.created(uri).entity(reply.getId()).build();
    }

    @GET
    @Path("/{id}/metadata")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response meta(@PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        return Response.ok(new JsonUserAnswerMetaDto(answer)).cacheControl(new Cache().minute()).build();
    }

    @GET
    @Path("/{id}/upvote")
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response getUpvote(@PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);
        final User user = us.getCurrentUser();

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        if (as.hasVoted(answer, user)) {
            return Response.noContent().build();
        } else {
            // Not an error per se, so don't throw with NotFoundException
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @PUT
    @Path("/{id}/upvote")
    public Response upvote(@PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);
        final User user = us.getCurrentUser();

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        if (!as.hasVoted(answer, user)) {
            as.upVote(user, answer);
        }

        return Response.created(uriInfo.getAbsolutePath()).build();
    }

    @DELETE
    @Path("/{id}/upvote")
    public Response removeUpvote(@PathParam("id") long id) {
        final UserAnswer answer = as.findById(id);
        final User user = us.getCurrentUser();

        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }

        if (as.hasVoted(answer, user)) {
            as.removeVote(user, answer);
        }

        return Response.noContent().build();
    }
}
