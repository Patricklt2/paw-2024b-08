package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import ar.edu.itba.paw.models.*;
import org.springframework.stereotype.Service;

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
    public UserThread create(final UserWithoutRoles user, final String title, final String body, final List<String> tags,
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
    public Optional<UserThread> findById(long id) {
        return userThreadDao.findById(id);
    }

    @Override
    public Pagination<UserThread> findByTagsPaginated(final List<Tag> tags, final int pageNum, final int pageSize){
        return userThreadDao.findByTagsIdsPaginated(tags.stream().map(Tag::getId).toList(), pageNum, pageSize);
    }

    @Override
    public Pagination<UserThread> findByUserPaginated(final User user, final int pageNum, final int pageSize){
        return userThreadDao.findByUserIdPaginated(user.getId(), pageNum, pageSize);
    }

    @Override
    public Pagination<UserThread> getPaginated(final int pageNum, final int pageSize){
        return userThreadDao.getPaginated(pageNum, pageSize);
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        if (!Objects.equals(thread.getId(), answer.getThreadId())) {
            throw new IllegalArgumentException("Answer doesn't belong to the thread");
        }

        userThreadDao.markCorrect(thread, answer);
    }

    @Override
    public List<SearchHit> searchByText(final String queryText, final boolean requireAllTerms){
        return userThreadDao.searchByText(queryText, requireAllTerms);
    }

    @Override
    public void deleteByThreadId(final long threadId){
        userThreadDao.deleteByThreadId(threadId);
    }

    @Override
    public void closeThreadById(final long threadId){
        try {
            userThreadDao.closeThreadById(threadId);
        } catch( InvalidEntryException e ) {
            throw new IllegalArgumentException("Thread is already closed.", e);
        }
    }

    //Everything below this line is deprecated and will be deleted in the near future

    @Override
    @Deprecated
    public List<UserThread> findByUser(final User user) {
        return userThreadDao.findByUserId(user.getId());
    }

    @Override
    @Deprecated
    public List<UserThread> findByTags(List<Tag> tags) {
        return userThreadDao.findByTagsIds(tags.stream().map(Tag::getId).toList());
    }

    @Override
    @Deprecated
    public long count() {
        return userThreadDao.count();
    }

    @Override
    @Deprecated
    public List<UserThread> get(int page, int pageSize) {
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("Page and pageSize must be greater than 0");
        }

        return userThreadDao.get(page, pageSize);
    }
}
