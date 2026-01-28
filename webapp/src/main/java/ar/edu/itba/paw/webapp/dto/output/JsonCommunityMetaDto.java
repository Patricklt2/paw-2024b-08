package ar.edu.itba.paw.webapp.dto.output;

import ar.edu.itba.paw.models.Community;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class JsonCommunityMetaDto {
    public static final String TYPE = "application/vnd.community.meta+json";

    private long followers;
    private long threads;
    private long articles;

    public JsonCommunityMetaDto(final Community community) {
        this.followers = community.getFollowerCount();
        this.threads = community.getPostsCount();
        this.articles = community.getArticleCount();
    }
}
