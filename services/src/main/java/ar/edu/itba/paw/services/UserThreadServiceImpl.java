package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.UserThreadDao;

@Service
public class UserThreadServiceImpl implements UserThreadService {
    private final UserThreadDao userThreadDao;

    private final TagService tagService;
    private final ImageService imageService;
    private final CommunityService communityService;
    private final UserService userService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserThreadServiceImpl.class);

    public UserThreadServiceImpl(UserThreadDao userThreadDao, TagService tagService, ImageService imageService,
            CommunityService communityService, UserService userService) {
        this.userThreadDao = userThreadDao;

        this.tagService = tagService;
        this.imageService = imageService;
        this.communityService = communityService;
        this.userService = userService;
    }

    @Override
    @Transactional
    public UserThread create(final User user, final String title, final String body,
            final List<String> tags, final List<byte[]> attachments, final String community) {
        LOGGER.debug("Creating thread for user {}", user);

        LOGGER.debug("Validating tags for thread");
        final List<Tag> t = tagService.getTags(tags);

        Community c = null;
        if (community != null && !community.isBlank()) {
            LOGGER.debug("Validating community for thread");
            c = communityService.findByName(community);

            if (c == null || c.isClosed()) {
                LOGGER.warn("Community not found");
                throw new NotFoundException("Community", null);
            }
        }

        if (t.size() != tags.size()) {
            LOGGER.warn("Some tags were not found");
        }

        if (t.isEmpty()) {
            throw new IllegalArgumentException("No valid tags provided");
        }

        LOGGER.debug("Creating images in DAO for thread");
        final List<Image> images = attachments.stream().map(imageService::create).toList();

        try {
            final UserThread thread = userThreadDao.create(user, title, body, t, images, c);
            LOGGER.debug("New thread {}", thread);

            LOGGER.info("Created thread {}", thread.getId());
            return thread;
        } catch (InvalidEntryException e) {
            LOGGER.error("User, Tag or Image (most probably User) not found", e);
            throw new NotFoundException("User", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserThread findById(long id) {
        LOGGER.debug("Searching for thread with id {}", id);
        return userThreadDao.find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UserThread getById(final long id) {
        final UserThread thread = findById(id);
        if (thread == null) {
            throw new NotFoundException("Thread");
        }
        return thread;
    }

    @Override
    @Transactional(readOnly = true)
    public UserThread getVisibleById(final long id) {
        final UserThread thread = findById(id);
        if (thread == null || thread.isHidden()) {
            throw new NotFoundException("Thread");
        }
        return thread;
    }

    @Override
    @Transactional
    public void markCorrect(UserThread thread, UserAnswer answer) {
        if (!thread.equals(answer.getThread())) {
            LOGGER.warn("Answer {} does not belong to thread {}", answer.getId(), thread.getId());
            throw new IllegalArgumentException("Answer does not belong to thread.");
        }

        userThreadDao.markCorrect(thread, answer);
        LOGGER.info("Marked answer {} as correct in thread {}", answer.getId(), thread.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserThread> searchByText(final String queryText, final boolean requireAllTerms) {
        LOGGER.debug("Searching for threads with query text {}", queryText);
        return userThreadDao.searchByText(queryText, requireAllTerms);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserThread> searchByTextAndTags(final String queryText, final List<Tag> tags,
            final boolean requireAllTerms) {
        LOGGER.debug("Searching for threads with query text: {} and tags: {}", queryText, tags);
        return userThreadDao.searchByTextAndTags(queryText, tags.stream().map(Tag::getId)
                .toList(), requireAllTerms);
    }

    @Override
    @Transactional
    public void deleteThread(final UserThread thread) {
        userThreadDao.delete(thread);
        LOGGER.info("Deleted thread with id {}", thread.getId());
    }

    @Override
    @Transactional
    public void closeThread(final UserThread thread) {
        try {
            userThreadDao.close(thread);
            LOGGER.info("Closed thread with id {}", thread.getId());
        } catch (InvalidEntryException e) {
            LOGGER.warn("Thread is already closed", e);
            throw new IllegalArgumentException("Thread is already closed.", e);
        }
    }

    @Override
    @Transactional
    public void openThread(final UserThread thread) {
        userThreadDao.open(thread);
        LOGGER.info("Opened thread with id {}", thread.getId());
    }

    @Override
    @Transactional
    public void setClosed(final UserThread thread, final boolean closed) {
        if (closed && !thread.isClosed()) {
            closeThread(thread);
        } else if (!closed && thread.isClosed()) {
            openThread(thread);
        }
    }

    @Override
    @Transactional
    public void hideThread(final UserThread thread) {
        try {
            userThreadDao.hide(thread);
            LOGGER.info("Hid thread with id {}", thread.getId());
        } catch (InvalidEntryException e) {
            LOGGER.warn("Thread is already hidden", e);
            throw new IllegalArgumentException("Thread is already hidden.", e);
        }
    }

    @Override
    @Transactional
    public void unhideThread(final UserThread thread) {
        userThreadDao.unhide(thread);
        LOGGER.info("Unhid thread with id {}", thread.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> list(final int start, final int limit, final String search,
            final List<String> tags, final String username, final String communityName, final String order) {
        final List<Tag> t = tagService.getTags(tags);

        if (communityName != null) {
            final Community community = communityService.findByName(communityName);

            if (community == null) {
                throw new NotFoundException("Community");
            }

            return getByCommunityPaginated(start, limit, community, order);
        } else if (search.isEmpty() && t.isEmpty()) {
            if (username != null) {
                final User user = userService.findByUsername(username);

                if (user == null) {
                    throw new NotFoundException("User");
                }

                return findByUserPaginated(user, start, limit, order);
            }

            return getPaginated(start, limit, order);
        } else if (search.isEmpty()) {
            return findByTagsPaginatedCreatedAtDesc(t, start, limit);
        }

        final List<UserThread> results = t.isEmpty()
                ? searchByText(search, false)
                : searchByTextAndTags(search, t, false);

        return new Pagination<>(results, 0, results.size() + 1, results.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginated(final int start, final int limit, final String order) {
        return switch (order) {
            case "newer" -> getPaginatedCreatedAtDesc(start, limit);
            case "older" -> getPaginatedCreatedAtAsc(start, limit);
            case "most_answers" -> getPaginatedAnswerCountDesc(start, limit);
            case "least_answers" -> getPaginatedAnswerCountAsc(start, limit);
            default -> getPaginatedTrending(start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginated(final int start, final int limit,
            final Community community, final String order) {
        return switch (order) {
            case "newer" -> getByCommunityPaginatedCreatedAtDesc(start, limit, community);
            case "older" -> getByCommunityPaginatedCreatedAtAsc(start, limit, community);
            case "most_answers" -> getByCommunityPaginatedAnswerCountDesc(start, limit, community);
            case "least_answers" -> getByCommunityPaginatedAnswerCountAsc(start, limit, community);
            default -> getByCommunityPaginatedTrending(start, limit, community);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginated(final User user, final int start, final int limit,
            final String order) {
        return switch (order) {
            case "newer" -> findByUserPaginatedCreatedAtDesc(user, start, limit);
            case "older" -> findByUserPaginatedCreatedAtAsc(user, start, limit);
            case "most_answers" -> findByUserPaginatedAnswerCountDesc(user, start, limit);
            case "least_answers" -> findByUserPaginatedAnswerCountAsc(user, start, limit);
            default -> findByUserPaginatedTrending(user, start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedCreatedAtAsc(final int start, final int limit) {
        LOGGER.debug("Getting all threads paginated > order createdAt ASC");
        return userThreadDao.getPaginatedCreatedAtAsc(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedCreatedAtDesc(final int start, final int limit) {
        LOGGER.debug("Getting all threads paginated > order createdAt DESC");
        return userThreadDao.getPaginatedCreatedAtDesc(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedAnswerCountAsc(final int start, final int limit) {
        LOGGER.debug("Getting all threads paginated > order answerCount ASC");
        return userThreadDao.getPaginatedAnswerCountAsc(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedAnswerCountDesc(final int start, final int limit) {
        LOGGER.debug("Getting all threads paginated > order answerCount DESC");
        return userThreadDao.getPaginatedAnswerCountDesc(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedTrending(final int start, final int limit) {
        LOGGER.debug("Getting all threads paginated > order popularity");
        return userThreadDao.getPaginatedTrending(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int start, final int limit,
            Community community) {
        LOGGER.debug("Getting all threads paginated in community > order createdAt ASC");
        return userThreadDao.getByCommunityPaginatedCreatedAtAsc(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int start, final int limit,
            Community community) {
        LOGGER.debug("Getting all threads paginated in community > order createdAt DESC");
        return userThreadDao.getByCommunityPaginatedCreatedAtDesc(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int start, final int limit,
            Community community) {
        LOGGER.debug("Getting all threads paginated in community > order answerCount ASC");
        return userThreadDao.getByCommunityPaginatedAnswerCountAsc(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int start, final int limit,
            Community community) {
        LOGGER.debug("Getting all threads paginated in community > order answerCount DESC");
        return userThreadDao.getByCommunityPaginatedAnswerCountDesc(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedTrending(final int start, final int limit,
            Community community) {
        LOGGER.debug("Getting all threads paginated in community > order popularity");
        return userThreadDao.getByCommunityPaginatedTrending(start, limit, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads by user {} > order createdAt ASC", user);
        return userThreadDao.findByUserPaginatedCreatedAtAsc(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads by user {} > order createdAt DESC", user);
        return userThreadDao.findByUserPaginatedCreatedAtDesc(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads by user {} > order answerCount ASC", user);
        return userThreadDao.findByUserPaginatedAnswerCountAsc(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads by user {} > order answerCount DESC", user);
        return userThreadDao.findByUserPaginatedAnswerCountDesc(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedTrending(final User user, final int start, final int limit) {
        LOGGER.debug("Searching for threads by user {} > order popularity", user);
        return userThreadDao.findByUserPaginatedTrending(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedCreatedAtAsc(final List<Tag> tags, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads with tags {} > order createdAt ASC", tags);
        return userThreadDao.findByTagsIdsPaginatedCreatedAtAsc(tags.stream().map(Tag::getId)
                .toList(), start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedCreatedAtDesc(final List<Tag> tags, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads with tags {} > order createdAt DESC", tags);
        return userThreadDao.findByTagsIdsPaginatedCreatedAtDesc(tags.stream().map(Tag::getId)
                .toList(), start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedAnswerCountAsc(final List<Tag> tags, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads with tags {} > order answerCount ASC", tags);
        return userThreadDao.findByTagsIdsPaginatedAnswerCountAsc(tags.stream().map(Tag::getId)
                .toList(), start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedAnswerCountDesc(final List<Tag> tags, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads with tags {} > order answerCount DESC", tags);
        return userThreadDao.findByTagsIdsPaginatedAnswerCountDesc(tags.stream().map(Tag::getId).toList(), start,
                limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedTrending(final List<Tag> tags, final int start,
            final int limit) {
        LOGGER.debug("Searching for threads with tags {} > order popularity", tags);
        return userThreadDao.findByTagsIdsPaginatedTrending(tags.stream().map(Tag::getId).toList(), start,
                limit);
    }

    @Override
    @Transactional(readOnly = true)
    public UserThread getRandomThread() {
        LOGGER.debug("Searching for a random thread.");
        return userThreadDao.getRandomThread();
    }

    @Override
    @Transactional(readOnly = true)
    public UserThread getRandomThreadInCommunity(final Community community) {
        LOGGER.debug("Searching for a random thread in community {}", community);
        return userThreadDao.getRandomThreadInCommunity(community);
    }
}
