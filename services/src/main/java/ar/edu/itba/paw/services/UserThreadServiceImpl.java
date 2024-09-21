package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import ar.edu.itba.paw.models.*;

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

    public UserThreadServiceImpl(UserThreadDao userThreadDao, TagService tagService, ImageService imageService) {
        this.userThreadDao = userThreadDao;

        this.tagService = tagService;
        this.imageService = imageService;
    }

    @Override
    @Transactional
    public UserThread create(final UserWithoutRoles user, final String title, final String body,
            final List<String> tags,
            final List<byte[]> attachments) {
        final List<Tag> t = tags.stream().map(name -> {
            Optional<Tag> tag = tagService.findByName(name);

            if (tag.isEmpty()) {
                throw new IllegalArgumentException("Tag not found: " + name);
            }

            return tag.get();
        }).toList();

        final List<Image> images = attachments.stream().map(imageService::create).toList();

        try {
            return userThreadDao.create(user, title, body, t, images);
        } catch (InvalidEntryException e) {
            throw new NotFoundException("User, Tag or Image (most probably User)", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserThread> findById(long id) {
        return userThreadDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginated(final List<Tag> tags, final int pageNum, final int pageSize) {
        return userThreadDao.findByTagsIdsPaginated(tags.stream().map(Tag::getId).toList(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginated(final User user, final int pageNum, final int pageSize) {
        return userThreadDao.findByUserIdPaginated(user.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginated(final int pageNum, final int pageSize) {
        return userThreadDao.getPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional
    public void markCorrect(UserThread thread, UserAnswer answer) {
        if (!Objects.equals(thread.getId(), answer.getThreadId())) {
            throw new IllegalArgumentException("Answer doesn't belong to the thread");
        }

        userThreadDao.markCorrect(thread, answer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserThread> searchByText(final String queryText, final boolean requireAllTerms) {
        return userThreadDao.searchByText(queryText, requireAllTerms);
    }

    @Override
    @Transactional
    public void deleteByThreadId(final long threadId) {
        userThreadDao.deleteByThreadId(threadId);
    }

    @Override
    @Transactional
    public void closeThreadById(final long threadId) {
        try {
            userThreadDao.closeThreadById(threadId);
        } catch (InvalidEntryException e) {
            throw new IllegalArgumentException("Thread is already closed.", e);
        }
    }
}
