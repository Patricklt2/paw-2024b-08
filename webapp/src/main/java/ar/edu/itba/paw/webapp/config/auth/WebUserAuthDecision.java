package ar.edu.itba.paw.webapp.config.auth;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserNotVerifiedException;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;

@Component("decisions")
public class WebUserAuthDecision {
    private final UserService us;
    private final UserThreadService ts;
    private final UserAnswerService as;
    private final UserArticleService ars;
    private final CommunityService cs;

    @Autowired
    public WebUserAuthDecision(UserService us, UserThreadService ts, UserAnswerService as, UserArticleService ars,
            CommunityService cs) {
        this.us = us;
        this.ts = ts;
        this.as = as;
        this.ars = ars;
        this.cs = cs;
    }

    /**
     * Checks if the user exists and is not blocked
     * 
     * @implNote
     *           1. The user must exist<br>
     *           2. The user must have the user role<br>
     *           3. The user must not have the blocked role<br>
     *
     * @param
     * @return The decision
     */
    public AuthorizationDecision usernameExists(String username) {
        User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        return new AuthorizationDecision(user.isUser() && !user.isBlocked());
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        return new AuthorizationDecision(!user.isBlocked());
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        return new AuthorizationDecision(Objects.equals(username, user.getUsername()) && !user.isBlocked());
    };

    /**
     * Checks if the user can see a thread
     *
     * @implNote
     *           1. The thread must exist<br>
     *           2. The thread must not be hidden<br>
     *
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canSeeThread(long threadId) {
        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        return new AuthorizationDecision(!thread.isHidden());
    }

    /**
     * Checks if the thread is owned by the logged user
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be the thread creator or an admin<br>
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        return new AuthorizationDecision(
                (Objects.equals(thread.getUser(), user) || user.isAdmin())
                        && !user.isBlocked()
                        && !thread.isHidden());
    }

    /**
     * Checks if the user can reply to a thread
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user can only reply once to a thread<br>
     *           3. The user must be a validated and non-blocked user<br>
     *           4. The thread must exist<br>
     *           4. The thread must not be closed or hidden<br>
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        return new AuthorizationDecision(!as.hasReplied(thread, user) && !user.isBlocked()
                && !thread.isClosed() && !thread.isHidden());
    }

    /**
     * Checks if the user can reply to a thread
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The thread must exist<br>
     *           3. The answer must exist<br>
     *           4. The user must be the thread creator<br>
     *           5. The user must be a validated and non-blocked user<br>
     *           6. The thread must not be closed or hidden<br>
     *           8. The answer must be part of the thread<br>
     *           7. The answer must be top-level<br>
     *           7. The answer must not be hidden<br>
     *
     * @param auth     The authentication object
     * @param threadId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision canSelectAnswer(Authentication auth, long threadId, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(Objects.equals(thread.getUser(), user) && !user.isBlocked()
                && !thread.isClosed() && !thread.isHidden() && Objects.equals(thread, answer.getThread())
                && answer.getLevel() == 0 && !answer.isHidden());
    }

    /**
     * Checks if the user can report a thread
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The thread must exist<br>
     *           4. The thread must not be hidden<br>
     *
     * @param auth     The authentication object
     * @param threadId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision canReportThread(Authentication auth, long threadId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        return new AuthorizationDecision(!user.isBlocked() && !thread.isHidden());
    }

    /**
     * Checks if the user can see an answer
     * 
     * @implNote
     *           1. The thread must exist<br>
     *           2. The answer must exist<br>
     *           3. The answer must be part of the thread<br>
     *           4. The answer must be top-level<br>
     * 
     * @param threadId The thread id to check
     * @param answerId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision canSeeAnswer(long threadId, long answerId) {
        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(Objects.equals(thread, answer.getThread()) && answer.getLevel() == 0);
    }

    /**
     * Checks if the user can report an article
     *
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The article must exist<br>
     *           4. The article must not be hidden<br>
     *
     * @param auth      The authentication object
     * @param articleId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision canReportArticle(Authentication auth, long articleId, String communityName) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserArticle article = ars.find(articleId);

        if (article == null) {
            throw new NotFoundException("Article");
        }

        boolean belongs = article.getCommunity().equals(cs.findByName(communityName));

        return new AuthorizationDecision(belongs && !user.isBlocked() && !article.isHidden());
    }

    /**
     * Checks if the user can delete an article
     *
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be an admin or the owner and non-blocked user<br>
     *           3. The article must exist<br>
     *           4. The article must not be hidden<br>
     *
     * @param auth      The authentication object
     * @param articleId The thread id to check
     * @return The decision
     */
    public AuthorizationDecision canDeleteArticle(Authentication auth, long articleId, String communityName) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserArticle article = ars.find(articleId);

        if (article == null) {
            throw new NotFoundException("Article");
        }

        boolean belongs = article.getCommunity().equals(cs.findByName(communityName));

        return new AuthorizationDecision(
                belongs && (user.isAdmin() || user.equals(article.getUser())) && !user.isBlocked()
                        && !article.isHidden());
    }

    /**
     * Checks if the user can reply to an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The thread must exist<br>
     *           4. The answer must exist<br>
     *           5. The thread must not be closed or hidden<br>
     *           6. The answer must not be hidden<br>
     *           7. The answer must be part of the thread<br>
     *           8. The answer must be top-level<br>
     *
     * @param auth     The authentication object
     * @param answerId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision canReplyAnswer(Authentication auth, long threadId, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserThread thread = ts.findById(threadId);

        if (thread == null) {
            throw new NotFoundException("Thread");
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(!user.isBlocked() && !thread.isClosed() && !thread.isHidden()
                && !answer.isHidden() && Objects.equals(thread, answer.getThread()) && answer.getLevel() == 0);
    }

    /**
     * Checks if the user can upvote an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user can only upvote once an answer<br>
     *           3. The user must be a validated and non-blocked user<br>
     *           4. The answer must exist<br>
     *           5. The answer must not be hidden<br>
     *           6. The answer must not be part of a hidden thread<br>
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(!as.hasVoted(answer, user) && !user.isBlocked()
                && !answer.isHidden() && !answer.getThread().isHidden());
    }

    /**
     * Checks if the user can remove an upvote to an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must have already upvoted the answer<br>
     *           3. The user must be a validated and non-blocked user<br>
     *           4. The answer must exist<br>
     *           5. The answer must not be hidden<br>
     *           6. The answer must not be part of a hidden thread<br>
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

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(as.hasVoted(answer, user) && !user.isBlocked()
                && !answer.isHidden() && !answer.getThread().isHidden());
    }

    /**
     * Checks if the user can report an answer
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The answer must exist<br>
     *           4. The answer must not be hidden<br>
     *           5. The answer must not be part of a hidden thread<br>
     *
     * @param auth     The authentication object
     * @param answerId The answer id to check
     * @return The decision
     */
    public AuthorizationDecision canReportAnswer(Authentication auth, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        UserAnswer answer = as.findById(answerId);

        if (answer == null) {
            throw new NotFoundException("Answer");
        }

        return new AuthorizationDecision(!user.isBlocked() && !answer.isHidden()
                && !answer.getThread().isHidden());
    }

    /**
     * Checks if the user can see a community
     *
     * @implNote
     *           1. The community must exist<br>
     *
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canSeeCommunity(String name) {
        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return new AuthorizationDecision(true);
    }

    /**
     * Checks if the user can see an article
     *
     * @implNote
     *           1. The community must exist<br>
     *           2. The article must exist<br>
     *           3. The article must be part of the community<br>
     *
     * @param name      The community name to check
     * @param articleId The article id to check
     * @return The decision
     */
    public AuthorizationDecision canSeeArticle(String name, long articleId) {
        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        UserArticle article = ars.find(articleId);

        if (article == null) {
            throw new NotFoundException("Article");
        }

        return new AuthorizationDecision(Objects.equals(community, article.getCommunity()));
    }

    /**
     * Checks if the user can post in a community
     *
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must have the user role<br>
     *           3. The user must not have the blocked role<br>
     *           4. The community must exist<br>
     *           5. The community must be open<br>
     *
     * @param auth The authentication object
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canPostInCommunity(Authentication auth, String name) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return new AuthorizationDecision(!user.isBlocked() && !community.isClosed());
    }

    /**
     * Checks if the user can follow a community
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The community must exist<br>
     *           4. The community must be open<br>
     *           5. The user must not be following the community<br>
     *
     * @param auth The authentication object
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canFollowCommunity(Authentication auth, String name) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return new AuthorizationDecision(!community.isClosed() && !user.isBlocked()
                && !cs.userIsInCommunity(user, community));
    }

    /**
     * Checks if the user can unfollow a community
     * 
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be a validated and non-blocked user<br>
     *           3. The community must exist<br>
     *           4. The community must be open<br>
     *           5. The user must be following the community<br>
     *
     * @param auth The authentication object
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canUnfollowCommunity(Authentication auth, String name) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        if (!user.isUser()) {
            throw new UserNotVerifiedException();
        }

        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return new AuthorizationDecision(!community.isClosed() && !user.isBlocked()
                && cs.userIsInCommunity(user, community));
    }

    /**
     * Checks if the user can close a community
     *
     * @implNote
     *           1. The user must be logged in<br>
     *           2. The user must be an admin<br>
     *           3. The community must exist<br>
     *           4. The community must be open<br>
     *
     * @param auth The authentication object
     * @param name The community name to check
     * @return The decision
     */
    public AuthorizationDecision canCloseCommunity(Authentication auth, String name) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return new AuthorizationDecision(!community.isClosed() && user.isAdmin());
    }
}
