package ar.edu.itba.paw.webapp.config.auth;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.UserContent;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserThreadService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component("decisions")
public class WebUserAuthDecision {
    @Autowired
    private UserThreadService ts;

    @Autowired
    private UserAnswerService as;

    @Autowired
    private UserArticleService ars;

    /**
     * Checks if the thread is controlled by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the thread creator or an admin<br>
     *
     * @param a The authentication supplier
     * @param c The request context
     * @return The decision
     */
    @SuppressWarnings("null")
    public AuthorizationDecision thread(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        return this.contentControl(ts::findById, a, c);
    }

    /**
     * Checks if the answer is controlled by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the answer creator or an admin<br>
     *
     * @param a The authentication supplier
     * @param c The request context
     * @return The decision
     */
    @SuppressWarnings("null")
    public AuthorizationDecision answer(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        return this.contentControl(as::findById, a, c);
    }

    /**
     * Checks if the article is controlled by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the article creator or an admin<br>
     *
     * @param a The authentication supplier
     * @param c The request context
     * @return The decision
     */
    @SuppressWarnings("null")
    public AuthorizationDecision article(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        return this.contentControl(ars::find, a, c);
    }

    /**
     * Checks if the account is editable by the logged user
     *
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the owner or an admin<br>
     *
     * @param a The authentication supplier
     * @param c The request context
     * @return The decision
     */
    public AuthorizationDecision account(final Supplier<Authentication> a,
            final RequestAuthorizationContext c) {
        final var details = this.details(a.get());
        if (details == null) {
            return new AuthorizationDecision(false);
        }

        final var user = details.getUser();
        final var id = c.getVariables().get("id");
        return new AuthorizationDecision(Objects.equals(id, user.getUsername()) || user.isAdmin());
    }

    /**
     * Checks if the content is controlled by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the content creator or an admin<br>
     *
     * @param f The content finder
     * @param a The authentication supplier
     * @param c The request context
     * @return The decision
     */
    private AuthorizationDecision contentControl(
            final Function<Long, UserContent> f,
            final Supplier<Authentication> a,
            final RequestAuthorizationContext c) {
        final var details = this.details(a.get());
        if (details == null) {
            return new AuthorizationDecision(false);
        }

        final var id = Long.parseLong(c.getVariables().get("id"));
        final var content = f.apply(id);
        if (content == null || content.isHidden()) {
            // Let the Controller decide
            return new AuthorizationDecision(true);
        }

        final var user = details.getUser();
        return new AuthorizationDecision(Objects.equals(content.getUser(), user) || user.isAdmin());
    }

    /**
     * Only return the details if the user is valid
     * 
     * @param auth The authentication data
     * @return The user details if valid auth, null otherwise
     */
    private WebUserDetails details(final Authentication auth) {
        return auth != null && auth.getPrincipal() instanceof WebUserDetails details
                ? details
                : null;
    }
}
