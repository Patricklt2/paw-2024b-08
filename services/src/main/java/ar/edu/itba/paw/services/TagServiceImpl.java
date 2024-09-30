package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.TagExistsException;
import ar.edu.itba.paw.models.exceptions.TagHierarchyException;
import ar.edu.itba.paw.persistence.TagDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
    public Optional<Tag> findById(long id) {
        LOGGER.debug("Retrieving tag with id {}", id);
        return tagDao.findById(id);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Optional<Tag> findByName(String name) {
        LOGGER.debug("Retrieving tag with name {}", name);
        return tagDao.findByName(name);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getChildTagsByParentTag(Tag parentTag) {
        LOGGER.debug("Retrieving child tags of tag with id {}", parentTag.getId());
        List<Tag> list = tagDao.getChildTagsByParentId(parentTag.getId());
        LOGGER.debug("Retrieved child tags {}", list);
        return list;
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Retrieving tags with page number {} and page size {}", pageNum, pageSize);
        return tagDao.getAllPaginated(pageNum, pageSize);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getAll() {
        LOGGER.debug("Retrieving all tags");
        return tagDao.getAll();
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getTopLevelTags() {
        LOGGER.debug("Retrieving top level tags");
        List<Tag> list = tagDao.getTopLevelTags();
        LOGGER.debug("Retrieved top level tags {}", list);
        return list;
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
    public void deleteTagById(final long id) {
        tagDao.deleteTagById(id);
        LOGGER.info("Deleted tag with id {}", id);
    }

    @Override
    @Transactional
    public void setTagHierarchy(Tag childTag, Tag categoryTag) {
        try {
            LOGGER.debug("Creating new hierarchy {} > {}", categoryTag, childTag);
            tagDao.setTagHierarchy(childTag, categoryTag);
            LOGGER.info("Created new hierarchy {} > {}", categoryTag, childTag);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Tag hierarchy exists or either of the tags are non existent.", e);
            throw new TagHierarchyException(e);
        }
    }

    @Override
    @Transactional
    public void removeTagHierarchy(Tag childTag, Tag categoryTag) {
        tagDao.removeTagHierarchy(childTag, categoryTag);
        LOGGER.info("Deleted tag hierarchy {} > {}", categoryTag, childTag);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getTags(List<String> tags){
        LOGGER.debug("Retrieving tags {} tags", tags);
        List<Tag> tagList = tagDao.getTags(tags);

        LOGGER.info("Retrieved tags {}", tagList);
        return tagList;
    }
}
