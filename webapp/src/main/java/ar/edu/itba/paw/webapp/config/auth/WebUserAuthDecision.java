package ar.edu.itba.paw.webapp.config.auth;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserThreadService;

@Controller
public class WebUserAuthDecision {
    private final UserThreadService ts;
    private final UserAnswerService as;

    @Autowired
    public WebUserAuthDecision(UserThreadService ts, UserAnswerService as) {
        this.ts = ts;
        this.as = as;
    }

    /**
     * Checks if the user is a validated and non-blocked user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must have the user role<br>
     *           3. The user must not have the blocked role<br>
     *
     * @param auth The authentication object
     * @return The decision
     */
    public AuthorizationDecision isValidated(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        return new AuthorizationDecision(user.isUser() && !user.isBlocked());
    }

    /**
     * Checks if the username is the same as the logged user's username
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The usernames must match<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param username The username to check
     * @return The decision
     */
    public AuthorizationDecision ownsProfile(Authentication auth, String username) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        return new AuthorizationDecision(
                Objects.equals(username, user.getUsername()) && user.isUser() && !user.isBlocked());
    };

    /**
     * Checks if the thread is owned by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the thread creator<br>
     *           3. The user must be a validated and non-blocked user<br>
     *           4. The thread must not be hidden<br>
     *
     * @param auth     The authentication object
     * @param threadId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision ownsThread(Authentication auth, long threadId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread", null);
        }

        return new AuthorizationDecision(
                (Objects.equals(thread.getUser(), user) || user.isAdmin())
                        && user.isUser()
                        && !user.isBlocked()
                        && !thread.getIsHidden());
    }

    /**
     * Checks if the user can reply to a thread
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user can only reply once to a thread<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param threadId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision canReplyThread(Authentication auth, long threadId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread", null);
        }

        return new AuthorizationDecision(!as.hasReplied(thread, user) && user.isUser() && !user.isBlocked());
    }

    /**
     * Checks if the user can upvote an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user can only upvote once an answer<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param answerId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision canUpvote(Authentication auth, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer", null);
        }

        return new AuthorizationDecision(!as.hasVoted(answer, user) && user.isUser() && !user.isBlocked());
    }

    /**
     * Checks if the user can remove an upvote to an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must have already upvoted the answer<br>
     *           3. The user must be a validated and non-blocked user<br>
     *
     * @param auth     The authentication object
     * @param answerId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision canRemoveUpvote(Authentication auth, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer", null);
        }

        return new AuthorizationDecision(as.hasVoted(answer, user) && user.isUser() && !user.isBlocked());
    }
}
