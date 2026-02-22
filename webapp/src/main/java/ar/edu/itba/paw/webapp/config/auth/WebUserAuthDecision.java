package ar.edu.itba.paw.webapp.config.auth;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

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
     * Checks if the thread is owned by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the thread creator or an admin<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param threadId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision ownsThread(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        final var auth = a.get();
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        final var user = details.getUser();
        if (!user.isUser() || user.isBlocked()) {
            return new AuthorizationDecision(false);
        }

        final var id = Long.parseLong(c.getVariables().get("id"));

        log.debug("Auth Type: {}", auth.getPrincipal().getClass());
        log.debug("Looking for thread with id: {}", id);

        final var thread = ts.findById(id);
        if (thread == null || thread.isHidden()) {
            // Let the Controller decide
            return new AuthorizationDecision(true);
        }

        return new AuthorizationDecision(Objects.equals(thread.getUser(), user) || user.isAdmin());
    }

    /**
     * Checks if the answer is owned by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the answer creator or an admin<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param threadId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision ownsAnswer(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        final var auth = a.get();
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        final var user = details.getUser();
        if (!user.isUser() || user.isBlocked()) {
            return new AuthorizationDecision(false);
        }

        final var id = Long.parseLong(c.getVariables().get("id"));
        final var answer = as.findById(id);
        if (answer == null || answer.isHidden()) {
            // Let the Controller decide
            return new AuthorizationDecision(true);
        }

        return new AuthorizationDecision(Objects.equals(answer.getUser(), user) || user.isAdmin());
    }

    /**
     * Checks if the article is owned by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the article creator or an admin<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param threadId The article id to check
     * @return The decision
     */
    public AuthorizationDecision ownsArticle(final Supplier<Authentication> a, final RequestAuthorizationContext c) {
        final var auth = a.get();
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        final var user = details.getUser();
        if (!user.isUser() || user.isBlocked()) {
            return new AuthorizationDecision(false);
        }

        final var id = Long.parseLong(c.getVariables().get("id"));
        final var article = ars.find(id);
        if (article == null || article.isHidden()) {
            // Let the Controller decide
            return new AuthorizationDecision(true);
        }

        return new AuthorizationDecision(Objects.equals(article.getUser(), user) || user.isAdmin());
    }
}
