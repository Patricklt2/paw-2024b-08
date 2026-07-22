package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.CommunityExistsException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.CommunityDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CommunityServiceImpl implements CommunityService {
    private final CommunityDao communityDao;

    private final TagService tagService;
    private final ImageService imageService;

    private final static Logger LOGGER = LoggerFactory.getLogger(CommunityServiceImpl.class);

    public CommunityServiceImpl(CommunityDao communityDao, TagService tagService, ImageService imageService) {
        this.communityDao = communityDao;

        this.tagService = tagService;
        this.imageService = imageService;
    }

    @Override
    @Transactional
    public Community create(final User creator, final String community, final byte[] image, final List<String> tags,
            final String description) {
        LOGGER.debug("Creating a community by user {}", creator);

        LOGGER.debug("Validating tags for community");
        final List<Tag> t = tagService.getTags(tags);

        if (t.size() != tags.size()) {
            LOGGER.warn("Some tags were not found");
        }

        if (t.isEmpty()) {
            throw new IllegalArgumentException("No valid tags provided");
        }

        LOGGER.debug("Creating images in DAO for Community");
        final Image communityPic = image == null ? null : imageService.create(image);

        try {
            final Community c = communityDao.create(creator, community, communityPic, t, description);
            LOGGER.debug("New community {}", c);

            LOGGER.info("Created community {}", c.getId());
            return c;
        } catch (InvalidEntryException e) {
            LOGGER.error("Community with name: {} .. already exists", community);
            throw new CommunityExistsException(e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Community findByName(String community) {
        LOGGER.debug("Searching for community {}", community);
        return communityDao.findByName(community);
    }

    @Override
    @Transactional(readOnly = true)
    public Community getByName(String community) {
        final Community c = findByName(community);
        if (c == null) {
            throw new NotFoundException("Community");
        }
        return c;
    }

    @Override
    @Transactional(readOnly = true)
    public Community getOpenByName(String community) {
        final Community c = getByName(community);
        if (c.isClosed()) {
            throw new NotFoundException("Community");
        }
        return c;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean userIsInCommunity(final User user, final Community community) {
        LOGGER.debug("Checking if user {} is in community {}", user, community);
        return communityDao.userIsInCommunity(user, community);
    }

    @Override
    @Transactional
    public void setCommunityPicture(final Community community, final byte[] image) {
        LOGGER.debug("Setting community picture to community {}", community);

        LOGGER.debug("Creating community picture in DAO for user {}", community);
        final Image communityPic = imageService.create(image);

        try {
            LOGGER.debug("Setting community picture {} to community {}", communityPic, community);
            communityDao.setCommunityPicture(community, communityPic);
            LOGGER.info("Set community picture {} to community {}", communityPic.getId(), community.getId());
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid community", e);
            throw new IllegalArgumentException("Invalid community");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<Community> getAllCommunitiesPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all communities with start {} and limit {}", start, limit);
        return communityDao.getAllCommunitiesPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Community, UserThread> getOneWeeklyThreadPerCommunity() {
        return communityDao.getOneWeeklyThreadPerCommunity();
    }

    @Override
    @Transactional
    public void openCommunity(final Community community) {
        LOGGER.debug("Opening community {}", community);

        try {
            communityDao.openCommunity(community);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Community {} already open, gracefully ignoring", community.getId());
        }
    }

    @Override
    @Transactional
    public void closeCommunity(final Community community) {
        LOGGER.debug("Closing community {}", community);

        try {
            communityDao.closeCommunity(community);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Community {} already closed, gracefully ignoring", community.getId());
        }
    }

    @Override
    @Transactional
    public void deleteCommunity(final Community community) {
        LOGGER.debug("Deleting community {}", community);

        try {
            communityDao.deleteCommunity(community);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Community {} does not exist, gracefully ignoring", community.getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Community> searchCommunitiesByText(String query) {
        LOGGER.debug("Searching for communities query:{}", query);

        return communityDao.searchCommunitiesByText(query);
    }
}
