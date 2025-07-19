package ar.edu.itba.paw.webapp.controller;

import java.net.URI;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Report;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserAnswerReport;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.UserArticleReport;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.UserThreadReport;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserReportsService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.input.ReportDto;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonReportDto;

@Component
@Path("reports")
public class UserReportsController {
    @Autowired
    private UserReportsService rs;

    @Autowired
    private UserService us;

    @Autowired
    private UserThreadService threads;

    @Autowired
    private UserAnswerService answers;

    @Autowired
    private UserArticleService articles;

    @Context
    private UriInfo uriInfo;

    /**
     * Generates a URI generator for the given URI info
     */
    static private <T extends Report> JsonPaginationDto.URIGenerator<T> generator(final UriInfo uriInfo) {
        return o -> uriInfo.getAbsolutePathBuilder().path(o.getId().toString()).build();
    }

    @GET
    @Path("/threads")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getThreadReportList(
            @BeanParam @Valid PaginationDto page,
            @DefaultValue("_") @QueryParam("status") String status) {
        final Pagination<UserThreadReport> reports = switch (status.toUpperCase()) {
            case "OPEN" -> rs.getOpenThreadReportsPaginated(page.getStart(), page.getLimit());
            case "APPROVED" -> rs.getApprovedThreadReportsPaginated(page.getStart(), page.getLimit());
            case "REJECTED" -> rs.getRejectedThreadReportsPaginated(page.getStart(), page.getLimit());
            default -> rs.getAllThreadReportsPaginated(page.getStart(), page.getLimit());
        };

        return PaginatedResponse.ok(reports, generator(uriInfo), uriInfo).build();
    }

    @GET
    @Path("/threads/{id}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getThreadReport(@PathParam("id") long id) {
        final UserThreadReport report = rs.getThreadReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        return Response.ok(new JsonReportDto(report, uriInfo)).cacheControl(new Cache().minute()).build();
    }

    @POST
    @Path("/threads")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response createThreadReport(@BeanParam @Valid ReportDto form) {
        final UserThread resource = threads.findById(form.getId());

        if (resource == null) {
            throw new NotFoundException("Thread not found");
        }

        final Report report = rs.reportUserThread(
                us.getCurrentUser(),
                resource,
                form.getBody());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(report.getId().toString()).build();

        return Response.created(uri).entity(report.getId()).build();
    }

    @PATCH
    @Path("/threads/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response changeThreadReportStatus(@PathParam("id") long id,
            @NotEmpty @FormDataParam("status") String status) {
        final UserThreadReport report = rs.getThreadReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        switch (status.toUpperCase()) {
            case "APPROVED" -> rs.approve(report);
            case "REJECTED" -> rs.reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }

        return Response.noContent().build();
    }

    @GET
    @Path("/answers")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getAnswersReportList(
            @BeanParam @Valid PaginationDto page,
            @DefaultValue("_") @QueryParam("status") String status) {
        final Pagination<UserAnswerReport> reports = switch (status.toUpperCase()) {
            case "OPEN" -> rs.getOpenAnswerReportsPaginated(page.getStart(), page.getLimit());
            case "APPROVED" -> rs.getApprovedAnswerReportsPaginated(page.getStart(), page.getLimit());
            case "REJECTED" -> rs.getRejectedAnswerReportsPaginated(page.getStart(), page.getLimit());
            default -> rs.getAllAnswerReportsPaginated(page.getStart(), page.getLimit());
        };

        return PaginatedResponse.ok(reports, generator(uriInfo), uriInfo).build();
    }

    @GET
    @Path("/answers/{id}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getAnswerReport(@PathParam("id") long id) {
        final UserAnswerReport report = rs.getAnswerReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        return Response.ok(new JsonReportDto(report, uriInfo)).cacheControl(new Cache().minute()).build();
    }

    @POST
    @Path("/answers")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response createAnswerReport(@BeanParam @Valid ReportDto form) {
        final UserAnswer resource = answers.findById(form.getId());

        if (resource == null) {
            throw new NotFoundException("Answer not found");
        }

        final Report report = rs.reportUserAnswer(
                us.getCurrentUser(),
                resource,
                form.getBody());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(report.getId().toString()).build();

        return Response.created(uri).entity(report.getId()).build();
    }

    @PATCH
    @Path("/answers/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response changeAnswerReportStatus(@PathParam("id") long id,
            @NotEmpty @FormDataParam("status") String status) {
        final UserAnswerReport report = rs.getAnswerReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        switch (status.toUpperCase()) {
            case "APPROVED" -> rs.approve(report);
            case "REJECTED" -> rs.reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }

        return Response.noContent().build();
    }

    @GET
    @Path("/articles")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getArticlesReportList(
            @BeanParam @Valid PaginationDto page,
            @DefaultValue("_") @QueryParam("status") String status) {
        final Pagination<UserArticleReport> reports = switch (status.toUpperCase()) {
            case "OPEN" -> rs.getOpenArticleReportsPaginated(page.getStart(), page.getLimit());
            case "APPROVED" -> rs.getApprovedArticleReportsPaginated(page.getStart(), page.getLimit());
            case "REJECTED" -> rs.getRejectedArticleReportsPaginated(page.getStart(), page.getLimit());
            default -> rs.getAllArticleReportsPaginated(page.getStart(), page.getLimit());
        };

        return PaginatedResponse.ok(reports, generator(uriInfo), uriInfo).build();
    }

    @GET
    @Path("/articles/{id}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getArticleReport(@PathParam("id") long id) {
        final UserArticleReport report = rs.getArticleReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        return Response.ok(new JsonReportDto(report, uriInfo)).cacheControl(new Cache().minute()).build();
    }

    @POST
    @Path("/articles")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response createArticleReport(@BeanParam @Valid ReportDto form) {
        final UserArticle resource = articles.find(form.getId());

        if (resource == null) {
            throw new NotFoundException("Article not found");
        }

        final Report report = rs.report(
                us.getCurrentUser(),
                resource,
                form.getBody());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(report.getId().toString()).build();

        return Response.created(uri).entity(report.getId()).build();
    }

    @PATCH
    @Path("/articles/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response changeArticleReportStatus(@PathParam("id") long id,
            @NotEmpty @FormDataParam("status") String status) {
        final UserArticleReport report = rs.getArticleReportById(id);

        if (report == null) {
            throw new NotFoundException("Report not found");
        }

        switch (status.toUpperCase()) {
            case "APPROVED" -> rs.approve(report);
            case "REJECTED" -> rs.reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }

        return Response.noContent().build();
    }
}
