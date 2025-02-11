package ar.edu.itba.paw.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Represents a hidden article entry.
 */
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "article_hidden")
public class UserArticleHidden {
    @Id
    @SuppressWarnings("unused")
    private long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "article_id")
    private UserArticle article;

    public UserArticleHidden(final UserArticle article) {
        this.article = article;
    }

    /**
     * For testing purposes
     *
     * @param id      Test id
     * @param article Test article
     */
    public UserArticleHidden(final long id, final UserArticle article) {
        this.id = id;
        this.article = article;
    }

    public UserArticle getArticle() {
        return article;
    }
}
