package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.persistence.UserDao;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

@Service
public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    private final EmailValidationService es;
    private final ImageService imageService;
    private final CommunityService communityService;
    private final PasswordEncoder passwordEncoder;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    public UserServiceImpl(final UserDao userDao, final EmailValidationService es,
            final PasswordEncoder passwordEncoder, final ImageService imageService,
            final CommunityService communityService) {
        this.userDao = userDao;
        this.es = es;
        this.passwordEncoder = passwordEncoder;
        this.imageService = imageService;
        this.communityService = communityService;
    }

    @Override
    @Transactional
    public User create(String email, String password, Languages language) {
        email = email.toLowerCase();
        LOGGER.debug("Creating user with email {}", email);

        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Email and password cannot be empty");
        }

        if (!email.endsWith("@itba.edu.ar")) {
            throw new IllegalArgumentException("Email isn't from ITBA");
        }

        try {
            final User user = userDao.create(email, passwordEncoder.encode(password), language);
            LOGGER.debug("New user {}", user);

            es.create(user);

            LOGGER.info("Created user {}", user.getId());
            return user;
        } catch (InvalidEntryException e) {
            LOGGER.warn("User already exists", e);
            throw new UserExistsException(e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(long id) {
        LOGGER.debug("Searching for user with id {}", id);
        return userDao.find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        LOGGER.debug("Searching for user with email {}", email);
        return userDao.findByEmail(email.toLowerCase());
    }

    @Override
    @Transactional(readOnly = true)
    public String getPasswordHash(User user) {
        LOGGER.debug("Searching for password hash of user {}", user);
        return user.password();
    }

    /**
     * Set a user's role in the service
     *
     * @param user The user to set the role for.
     * @param role The role to be assigned to the user.
     * @throws NotFoundException If the user doesn't exist.
     */
    private void setUserRole(final User user, final Roles role) {
        try {
            LOGGER.debug("Setting role {} to user {}", role, user);
            userDao.setUserRole(user, role);
            LOGGER.info("Set role {} to user {}", role, user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("User not found", e);
            throw new NotFoundException("User", e);
        }
    }

    /**
     * Remove a user's role in the service
     *
     * @param user The user to remove the role from.
     * @param role The role to be assigned to the user.
     * @throws NotFoundException If the user doesn't exist.
     */
    private void removeUserRole(final User user, final Roles role) {
        try {
            LOGGER.debug("Removing role {} from user {}", role, user);
            userDao.removeUserRole(user, role);
            LOGGER.info("Removed role {} from user {}", role, user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("User not found", e);
            throw new NotFoundException("User", e);
        }
    }

    @Override
    @Transactional
    public void followCommunity(final User user, final Community community) {
        try {
            LOGGER.debug("Removing community {} from user {}", community, user);
            userDao.setUserCommunity(user, community);
            LOGGER.info("Removed community {} from user {}", community, user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("User not found", e);
            throw new NotFoundException("User", e);
        }
    }

    @Override
    @Transactional
    public void unfollowCommunity(final User user, final Community community) {
        try {
            LOGGER.debug("Removing community {} from user {}", community, user);
            userDao.removeUserCommunity(user, community);
            LOGGER.info("Removed community {} from user {}", community, user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("User not found", e);
            throw new NotFoundException("User", e);
        }
    }

    @Override
    @Transactional
    public void subscribe(final User user, final Community community) {
        if (!communityService.userIsInCommunity(user, community)) {
            followCommunity(user, community);
        }
    }

    @Override
    @Transactional
    public void unsubscribe(final User user, final Community community) {
        if (communityService.userIsInCommunity(user, community)) {
            unfollowCommunity(user, community);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();
        LOGGER.debug("Session: {}", session);

        if (session != null) {
            LOGGER.debug("Searching for user with email {}", session.getName());
            return userDao.findByEmail(session.getName());
        }

        LOGGER.debug("Annonymous user");
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<User> getAllUsersPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for users with start {} and limit {}", start, limit);
        return userDao.getAllUsersPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<User> getAllBlockedUsersPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for blocked users with start {} and limit {}", start, limit);
        return userDao.getAllBlockedUsersPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<User> getUsersByRolePaginated(final String role, final int start, final int limit) {
        return switch (role) {
            case "blocked" -> getAllBlockedUsersPaginated(start, limit);
            default -> getAllUsersPaginated(start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<User> getAllUsersPaginatedScore(final int start, final int limit) {
        LOGGER.debug("Searching for users with start {} and limit {} > ordering by score", start, limit);
        return userDao.getAllUsersPaginatedScore(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<User> getAllUsersByCommunityPaginated(final int start, final int limit,
            Community community) {
        LOGGER.debug("Searching for users in community {} with start {} and limit {}", community, start, limit);
        return userDao.getAllUsersByCommunityPaginated(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getPodium() {
        LOGGER.debug("Getting User podium");
        return getAllUsersPaginatedScore(1, 3).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String user) {
        LOGGER.debug("Searching for user with username {}", user);
        final String email = String.format("%s@itba.edu.ar", user);

        return userDao.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public User getByUsername(String user) {
        final User u = findByUsername(user);
        if (u == null) {
            throw new NotFoundException("User");
        }
        return u;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsersByText(String query) {
        LOGGER.debug("Searching for users query:{}", query);

        return userDao.searchUsersByText(query);
    }

    @Override
    @Transactional
    public void removeUserPicture(User user) {
        LOGGER.debug("Removing profile picture from user {}", user);
        Long profilePicture = user.getProfilePicture();
        if (profilePicture != null) {
            imageService.delete(profilePicture);
        }
    }

    @Override
    @Transactional
    public void setUserPicture(User user, byte[] image) {
        LOGGER.debug("Setting profile picture to user {}", user);

        LOGGER.debug("Creating profile picture in DAO for user {}", user);
        final Image pfp = imageService.create(image);

        try {
            LOGGER.debug("Setting profile picture {} to user {}", pfp, user);
            userDao.setUserPicture(user, pfp);
            LOGGER.info("Set profile picture {} to user {}", pfp.getId(), user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user profile picture", e);
            throw new IllegalArgumentException("Invalid user profile picture");
        }
    }

    @Override
    @Transactional
    public void setUserPicture(User user, long image) {
        LOGGER.debug("Setting profile picture to user {}", user);

        LOGGER.debug("Searching profile picture in DAO for user {}", user);
        final Image pfp = imageService.findById(image);

        if (pfp == null) {
            LOGGER.error("Image not found");
            throw new NotFoundException("Image");
        }

        try {
            LOGGER.debug("Setting profile picture {} to user {}", pfp, user);
            userDao.setUserPicture(user, pfp);
            LOGGER.info("Set profile picture {} to user {}", pfp.getId(), user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user profile picture", e);
            throw new IllegalArgumentException("Invalid user profile picture");
        }
    }

    @Override
    @Transactional
    public void setPreferredLanguage(final User user, final String language) {
        LOGGER.debug("Setting language to user {}", user);

        try {
            LOGGER.debug("Setting language {} to user {}", language, user);
            userDao.setPreferredLanguage(user, Languages.Type.fromLanguageCode(language).get());
            LOGGER.info("Set language {} to user {}", Languages.Type.fromLanguageCode(language).get(), user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid language", e);
            throw new IllegalArgumentException("Invalid language");
        }
    }

    @Override
    @Transactional
    public void verifyUser(final User user) {
        LOGGER.debug("Verifying user {}", user);

        final EmailValidation v = es.findById(user.getId());

        if (!v.getUser().equals(user)) {
            LOGGER.error("User and validation don't match");
            throw new IllegalArgumentException("User and validation don't match");
        }

        try {
            this.setUserRole(user, Roles.Type.USER.get());
            es.delete(v);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user role", e);
            throw new IllegalArgumentException("Invalid user role");
        }

        LOGGER.info("Verified user {}", user.getId());
    }

    @Override
    @Transactional
    public User verifyByToken(final String username, final String token) {
        final EmailValidation ev = es.findByToken(token);

        if (ev == null) {
            throw new NotFoundException("Token");
        }

        final User user = ev.getUser();

        if (!username.equals(user.getUsername())) {
            throw new NotFoundException("Token");
        }

        verifyUser(user);
        return user;
    }

    @Override
    @Transactional
    public void blockUser(final User user) {
        try {
            LOGGER.debug("Blocking user {}", user);
            this.setUserRole(user, Roles.Type.BLOCKED.get());
            LOGGER.info("Blocked user {}", user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user role", e);
            throw new IllegalArgumentException("Invalid user role");
        }
    }

    @Override
    @Transactional
    public void makeAdmin(final User user) {
        try {
            LOGGER.debug("Making user {} an admin", user);
            this.setUserRole(user, Roles.Type.ADMIN.get());
            LOGGER.info("Added user {} as admin", user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user role", e);
            throw new IllegalArgumentException("Invalid user role");
        }
    }

    @Override
    @Transactional
    public void removeAdmin(final User user) {
        try {
            LOGGER.debug("Removing user {} from admins", user);
            this.removeUserRole(user, Roles.Type.ADMIN.get());
            LOGGER.info("Removed user {} as admin", user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user role", e);
            throw new IllegalArgumentException("Invalid user role");
        }
    }

    @Override
    @Transactional
    public void unblockUser(final User user) {
        try {
            LOGGER.debug("Unblocking user {}", user);
            this.removeUserRole(user, Roles.Type.BLOCKED.get());
            LOGGER.info("Unblocked user {}", user.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid user role", e);
            throw new IllegalArgumentException("Invalid user role");
        }
    }

    @Override
    @Transactional
    public void setAdmin(final User user, final boolean admin) {
        if (admin && !user.isAdmin()) {
            makeAdmin(user);
        } else if (!admin && user.isAdmin()) {
            removeAdmin(user);
        }
    }

    @Override
    @Transactional
    public void setBlocked(final User user, final boolean blocked) {
        if (blocked && !user.isBlocked()) {
            blockUser(user);
        } else if (!blocked && user.isBlocked()) {
            unblockUser(user);
        }
    }

    @Override
    @Transactional
    public List<Languages> getSupportedLanguages() {
        LOGGER.debug("Getting supported languages");
        return userDao.getSupportedLanguages();
    }
}
