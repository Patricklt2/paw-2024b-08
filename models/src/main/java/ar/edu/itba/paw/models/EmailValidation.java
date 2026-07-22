package ar.edu.itba.paw.models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Represents the email validation scheme
 */
@Entity
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Table(name = "email_validation")
public class EmailValidation {
    @Id
    @Column(name = "user_id", updatable = false)
    private long userId;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true, nullable = false)
    private String token;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Date createdAt;

    /**
     * @param user  The identifier of the user to validate.
     * @param token The token that will be used to validate the user.
     */
    public EmailValidation(final User user, final String token) {
        this.user = user;
        this.token = token;
    }

    @Override
    public String toString() {
        return String.format("%s[userId=%d, token=%s]", getClass().getSimpleName(), getUserId(), getToken());
    }
}
