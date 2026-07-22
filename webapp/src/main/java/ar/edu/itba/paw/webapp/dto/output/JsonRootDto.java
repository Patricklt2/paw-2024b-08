package ar.edu.itba.paw.webapp.dto.output;

import java.net.URI;

import javax.ws.rs.core.UriInfo;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonRootDto {
    public static final String TYPE = "application/vnd.root+json";

    private RootLinksDto links;

    @Getter
    @Setter
    @NoArgsConstructor
    private static class RootLinksDto extends BaseLinksDto {
        private String thread;
        private String answer;
        private String article;
        private String user;
        private String community;
        private String report;
        private String tag;
        private String image;

        public RootLinksDto(final URI self, final String thread, final String answer, final String article,
                final String user, final String community, final String report, final String tag,
                final String image) {
            super(self);
            this.thread = thread;
            this.answer = answer;
            this.article = article;
            this.user = user;
            this.community = community;
            this.report = report;
            this.tag = tag;
            this.image = image;
        }
    }

    public JsonRootDto(final UriInfo uri) {
        this.links = new RootLinksDto(
                uri.getBaseUriBuilder().build(),
                JsonUserThreadDto.template(uri),
                JsonUserAnswerDto.template(uri),
                JsonUserArticleDto.template(uri),
                JsonUserDto.template(uri),
                JsonCommunityDto.template(uri),
                JsonReportDto.template(uri),
                JsonTagDto.template(uri),
                JsonImageDto.template(uri));
    }
}
