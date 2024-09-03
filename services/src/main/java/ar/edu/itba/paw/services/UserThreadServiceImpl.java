package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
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
    public UserThread create(final User user, final String title, final String body, final List<String> tags,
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
    public long count() {
        return userThreadDao.count();
    }

    @Override
    public List<UserThread> get(int page, int pageSize) {
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("Page and pageSize must be greater than 0");
        }

        return userThreadDao.get(page, pageSize);
    }

    @Override
    public Optional<UserThread> findById(long id) {
        return userThreadDao.findById(id);
    }

    @Override
    public List<UserThread> findByUser(final User user) {
        return userThreadDao.findByUserId(user.getId());
    }

    @Override
    public List<UserThread> findByTags(List<Tag> tags) {
        return userThreadDao.findByTagsIds(tags.stream().map(Tag::getId).toList());
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        if (!Objects.equals(thread.getId(), answer.getThreadId())) {
            throw new IllegalArgumentException("Answer doesn't belong to the thread");
        }

        userThreadDao.markCorrect(thread, answer);
    }
}
