package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;
import java.util.List;

import javax.ws.rs.core.UriInfo;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Report;
import ar.edu.itba.paw.models.UserAnswerReport;
import ar.edu.itba.paw.models.UserArticleReport;
import ar.edu.itba.paw.models.UserContent;
import ar.edu.itba.paw.models.UserThreadReport;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class JsonReportDto {
    private Long id;
    private String type;
    private String status;
    private String body;
    private String created_at;
    private URI resource;
    private URI user;

    private JsonReportDto(final Report report, final String type, final UserContent content, final UriInfo uri) {
        this(
                report.getId(),
                type,
                report.getReportStatus().toString(),
                report.getReportReason(),
                report.getReportDate().toString(),
                uri.getBaseUriBuilder().path(type).path(content.getId().toString()).build(),
                uri.getBaseUriBuilder().path("users").path(report.getUser().getUsername()).build());
    }

    /**
     * Create an UserReport entity for a thread.
     */
    public JsonReportDto(final UserThreadReport report, final UriInfo uri) {
        this(report, "threads", report.getReportedThread(), uri);
    }

    /**
     * Create an UserReport entity for an answer.
     */
    public JsonReportDto(final UserAnswerReport report, final UriInfo uri) {
        this(report, "answers", report.getReportedAnswer(), uri);
    }

    /**
     * Create an UserReport entity for an article.
     */
    public JsonReportDto(final UserArticleReport report, final UriInfo uri) {
        this(report, "articles", report.getReportedArticle(), uri);
    }

    /**
     * Create an UserReport entity if you are using generics.
     * 
     * @apiNote Nasty
     */
    private static JsonReportDto constructor(final Report report, final UriInfo uri) {
        // Jokes on you Java, if you can't determine the type for me, I'll do it myself
        if (report instanceof UserThreadReport r)
            return new JsonReportDto(r, uri);
        if (report instanceof UserAnswerReport r)
            return new JsonReportDto(r, uri);
        if (report instanceof UserArticleReport r)
            return new JsonReportDto(r, uri);

        throw new IllegalArgumentException("Unknown report type: " + report.getClass().getName());
    }

    @Getter
    @Setter
    @NoArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Paged<T extends Report> {
        private List<JsonReportDto> results;

        public Paged(final Pagination<T> pagination, final UriInfo uri) {
            this.results = pagination.getContent().stream().map(e -> JsonReportDto.constructor(e, uri)).toList();
        }
    }
}
