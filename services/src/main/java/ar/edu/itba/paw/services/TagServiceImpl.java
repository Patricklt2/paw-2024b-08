package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.TagDao;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TagServiceImpl implements TagService {
    private final TagDao tagDao;

    public TagServiceImpl(final TagDao tagDao) {
        this.tagDao = tagDao;
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Optional<Tag> findById(long id) {
        return tagDao.findById(id);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Optional<Tag> findByName(String name) {
        return tagDao.findByName(name);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getChildTagsByParentTag(Tag parentTag) {
        return tagDao.getChildTagsByParentId(parentTag.getId());
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize) {
        return tagDao.getAllPaginated(pageNum, pageSize);
    }

    @Override
    @Cacheable("tags")
    @Transactional(readOnly = true)
    public List<Tag> getTopLevelTags() {
        return tagDao.getTopLevelTags();
    }
}
