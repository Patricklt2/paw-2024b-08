package ar.edu.itba.paw.models;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Represents a hidden article entry.
 */
@Entity
@Table(name = "article_hidden")
public class UserArticleHidden {
    @Id
    @SuppressWarnings("unused")
    private long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "article_id")
    private UserArticle article;

    @SuppressWarnings("unused")
    UserArticleHidden() {
        // Happy Hibernate noises
    }

    public UserArticleHidden(final UserArticle article) {
        this.article = article;
    }

    public UserArticle getArticle() {
        return article;
    }
}
