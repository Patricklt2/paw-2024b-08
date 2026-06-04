package ar.edu.itba.paw.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.UserArticleDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserArticleServiceImpl implements UserArticleService {
    private final UserArticleDao userArticleDao;

    private final TagService tagService;
    private final ImageService imageService;
    private final CommunityService communityService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserArticleServiceImpl.class);

    public UserArticleServiceImpl(UserArticleDao userArticleDao, TagService tagService, ImageService imageService,
            CommunityService communityService) {
        this.userArticleDao = userArticleDao;

        this.tagService = tagService;
        this.imageService = imageService;
        this.communityService = communityService;
    }

    @Override
    @Transactional
    public UserArticle create(final User user, final String title, final String body, final List<String> tags,
            final List<byte[]> attachments, final String community) {
        LOGGER.debug("Creating article for user {}", user);

        if (title.isBlank() || body.isBlank()) {
            LOGGER.warn("Title or body are empty");
            throw new IllegalArgumentException("Title and body cannot be empty");
        }

        LOGGER.debug("Validating tags for article");
        final List<Tag> t = tagService.getTags(tags);

        if (t.size() != tags.size()) {
            LOGGER.warn("Some tags were not found");
        }

        if (t.isEmpty()) {
            throw new IllegalArgumentException("No valid tags provided");
        }

        if (community == null || community.isBlank()) {
            throw new IllegalArgumentException("Community cannot be empty");
        }

        LOGGER.debug("Finding community {}", community);
        final Community c = communityService.findByName(community);

        if (c == null || c.isClosed()) {
            LOGGER.warn("Community not found");
            throw new NotFoundException("Community", null);
        }

        LOGGER.debug("Creating images in DAO for article");
        List<Image> images = attachments.stream().map(imageService::create).toList();

        final UserArticle ua;
        try {
            ua = userArticleDao.create(user, title, body, t, images, c);
            LOGGER.debug("New article {}", ua);
        } catch (InvalidEntryException e) {
            LOGGER.warn("User not found", e);
            throw new NotFoundException("User", e);
        }

        LOGGER.info("Created article with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional(readOnly = true)
    public UserArticle find(final long id) {
        LOGGER.debug("Finding article with id {}", id);
        return userArticleDao.find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UserArticle getVisibleById(final long id) {
        final UserArticle article = find(id);
        if (article == null || article.isHidden()) {
            throw new NotFoundException("Article");
        }
        return article;
    }

    @Override
    @Transactional
    public void hide(final UserArticle article) {
        LOGGER.debug("Hiding article {}", article);

        try {
            userArticleDao.hide(article);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Article already hidden", e);
            throw new IllegalArgumentException("Article is already hidden");
        }
    }

    @Override
    @Transactional
    public void unhide(final UserArticle article) {
        LOGGER.debug("Unhiding article {}", article);

        try {
            userArticleDao.unhide(article);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Article already unhidden", e);
            throw new IllegalArgumentException("Article is already unhidden");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticle> getByCommunityPaginated(final Community community, final int start,
            final int limit, final String order) {
        return switch (order) {
            case "older" -> getByCommunityPaginatedCreatedAtAsc(community, start, limit);
            default -> getByCommunityPaginatedCreatedAtDesc(community, start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticle> getByCommunityNamePaginated(final String communityName, final int start,
            final int limit, final String order) {
        return getByCommunityPaginated(communityService.getByName(communityName), start, limit, order);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticle> getByCommunityPaginatedCreatedAtAsc(final Community community, final int start,
            final int limit) {
        LOGGER.debug("Getting articles for community {} in index {} > order created at asc", community, start);
        return userArticleDao.getByCommunityPaginatedCreatedAtAsc(community, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticle> getByCommunityPaginatedCreatedAtDesc(final Community community, final int start,
            final int limit) {
        LOGGER.debug("Getting articles for community {} in index {} > order created at desc", community, start);
        return userArticleDao.getByCommunityPaginatedCreatedAtDesc(community, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserArticle> searchArticlesByText(String query) {
        LOGGER.debug("Searching for articles query:{}", query);

        return userArticleDao.searchArticlesByText(query);
    }
}
