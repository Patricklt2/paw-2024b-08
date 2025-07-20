package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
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
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.input.UserThreadDto;
import ar.edu.itba.paw.webapp.dto.input.UserThreadSettingsDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserAnswerDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserThreadDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUserThreadMetaDto;

@Component
@Path("threads")
public class UserThreadsController {
    @Autowired
    private UserThreadService ts;

    @Autowired
    private UserAnswerService as;

    @Autowired
    private UserService us;

    @Autowired
    private TagService tas;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    public Response list(
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("") @QueryParam("search") String search,
            @QueryParam("filter") List<String> tl,
            @QueryParam("user") final String username,
            @DefaultValue("_") @QueryParam("order") final String order) {
        final Pagination<UserThread> threads;

        final List<Tag> tags = tas.getTags(tl);

        if (search.isEmpty() && tags.isEmpty()) {
            if (username != null) {
                final User user = us.findByUsername(username);

                if (user == null) {
                    throw new NotFoundException("User");
                }

                threads = switch (order) {
                    case "newer" -> ts.findByUserPaginatedCreatedAtDesc(user, page.getStart(), page.getLimit());
                    case "older" -> ts.findByUserPaginatedCreatedAtAsc(user, page.getStart(), page.getLimit());
                    case "most_answers" ->
                        ts.findByUserPaginatedAnswerCountDesc(user, page.getStart(), page.getLimit());
                    case "least_answers" ->
                        ts.findByUserPaginatedAnswerCountAsc(user, page.getStart(), page.getLimit());
                    default -> ts.findByUserPaginatedTrending(user, page.getStart(), page.getLimit());
                };
            } else {
                threads = switch (order) {
                    case "newer" -> ts.getPaginatedCreatedAtDesc(page.getStart(), page.getLimit());
                    case "older" -> ts.getPaginatedCreatedAtAsc(page.getStart(), page.getLimit());
                    case "most_answers" ->
                        ts.getPaginatedAnswerCountDesc(page.getStart(), page.getLimit());
                    case "least_answers" ->
                        ts.getPaginatedAnswerCountAsc(page.getStart(), page.getLimit());
                    default -> ts.getPaginatedTrending(page.getStart(), page.getLimit());
                };
            }
        } else if (search.isEmpty()) {
            threads = ts.findByTagsPaginatedCreatedAtDesc(tags, page.getStart(), page.getLimit());
        } else {
            final List<UserThread> results = tags.isEmpty()
                    ? ts.searchByText(search, false)
                    : ts.searchByTextAndTags(search, tags, false);

            threads = new Pagination<>(results, 0, results.size() + 1, results.size());
        }

        return PaginatedResponse.ok(threads, JsonUserThreadDto.Paged::new, uriInfo).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response get(@Context Request req, @PathParam("id") final long id) {
        final UserThread thread = ts.findById(id);

        if (thread == null || thread.isHidden()) {
            throw new NotFoundException("Thread");
        }

        final EntityTag tag = new EntityTag(String.valueOf(thread.getVersion()));
        final Response.ResponseBuilder res = req.evaluatePreconditions(tag);

        if (res != null) {
            return res.cacheControl(new Cache().hour()).build();
        }

        return Response.ok(new JsonUserThreadDto(thread, uriInfo))
                .cacheControl(new Cache().hour())
                .tag(tag)
                .build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response create(@BeanParam @Valid final UserThreadDto form) {
        final UserThread thread = ts.create(
                us.getCurrentUser(),
                form.getTitle(),
                form.getBody(),
                form.getTags(),
                List.of(),
                form.getCommunity());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(thread.getId().toString()).build();

        return Response.created(uri).entity(thread.getId().toString()).build();
    }

    @PATCH
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response update(
            @PathParam("id") final long id,
            @BeanParam @Valid final UserThreadSettingsDto form) {
        final UserThread thread = ts.findById(id);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        if (form.getCorrect() != null) {
            final UserAnswer answer = as.findById(form.getCorrect());

            if (answer == null) {
                throw new NotFoundException("Answer");
            }

            ts.markCorrect(thread, answer);
        }

        if (form.getClosed() != null) {
            if (form.getClosed().equals("0") && thread.isClosed()) {
                ts.openThread(thread);
            } else if (!thread.isClosed()) {
                ts.closeThread(thread);
            }
        }

        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") final long id) {
        final UserThread thread = ts.findById(id);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        ts.hideThread(thread);

        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/metadata")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response meta(@PathParam("id") final long id) {
        final UserThread thread = ts.findById(id);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        return Response.ok(new JsonUserThreadMetaDto(thread)).cacheControl(new Cache().minute()).build();
    }

    @GET
    @Path("/{id}/answers")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response answers(
            @PathParam("id") final long id,
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("_") @QueryParam("order") final String order) {
        final UserThread thread = ts.findById(id);

        if (thread == null) {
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
}
