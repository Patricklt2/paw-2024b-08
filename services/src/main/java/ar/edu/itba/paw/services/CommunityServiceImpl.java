package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.CommunityDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public Community create(final User creator, final String community, final List<byte[]> attachments, final List<String> tags){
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
        final Image image = attachments.stream().map(imageService::create).toList().getFirst();

        try {
            final Community c = communityDao.create(creator, community, image, t);
            LOGGER.debug("New community {}", c);

            LOGGER.info("Created community {}", c.getId());
            return c;
        } catch (InvalidEntryException e) {
            LOGGER.error("User, Tag or Image (most probably User) not found", e);
            throw new NotFoundException("User", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Community findByName(String community){
        return communityDao.findByName(community);
    }
}
