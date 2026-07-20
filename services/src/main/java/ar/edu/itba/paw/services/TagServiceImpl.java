package ar.edu.itba.paw.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.TagExistsException;
import ar.edu.itba.paw.persistence.TagDao;

@Service
public class TagServiceImpl implements TagService {
    private final TagDao tagDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(TagServiceImpl.class);

    public TagServiceImpl(final TagDao tagDao) {
        this.tagDao = tagDao;
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Tag findById(long id) {
        LOGGER.debug("Retrieving tag with id {}", id);
        return tagDao.find(id);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Tag findByName(String name) {
        LOGGER.debug("Retrieving tag with name {}", name);
        return tagDao.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Tag getByName(String name) {
        final Tag tag = findByName(name);
        if (tag == null) {
            throw new NotFoundException("Tag");
        }

        return tag;
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getAll() {
        LOGGER.debug("Retrieving all tags");
        return tagDao.getAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getTrending() {
        LOGGER.debug("Retrieving trending tags");
        return tagDao.getTrending();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> list(final boolean trending) {
        return trending ? getTrending() : getAll();
    }

    @Override
    @Transactional
    public Tag create(String tag) {
        try {
            LOGGER.debug("Creating new tag {}", tag);
            Tag t = tagDao.create(tag);
            LOGGER.info("Created new tag {}", t);
            return t;
        } catch (InvalidEntryException e) {
            LOGGER.warn("Tag already exists", e);
            throw new TagExistsException(e);
        }
    }

    @Override
    @Transactional
    public void deleteTag(final Tag tag) {
        tagDao.delete(tag);
        LOGGER.info("Deleted tag with id {}", tag.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getTags(List<String> tags) {
        LOGGER.debug("Retrieving tags {}", tags);
        return tagDao.getTags(tags);
    }
}
