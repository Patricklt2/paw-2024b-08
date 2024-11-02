package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Objects;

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

    private final static Logger LOGGER = LoggerFactory.getLogger(UserThreadServiceImpl.class);

    public UserThreadServiceImpl(UserThreadDao userThreadDao, TagService tagService, ImageService imageService, CommunityService communityService) {
        this.userThreadDao = userThreadDao;

        this.tagService = tagService;
        this.imageService = imageService;
        this.communityService = communityService;
    }

    @Override
    @Transactional
    public UserThread create(final User user, final String title, final String body,
            final List<String> tags, final List<byte[]> attachments, final String community) {
        LOGGER.debug("Creating thread for user {}", user);

        LOGGER.debug("Validating tags for thread");
        final List<Tag> t = tagService.getTags(tags);

        LOGGER.debug("Validating community for thread");
        final Community c = communityService.findByName(community);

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
    @Transactional
    public void markCorrect(UserThread thread, UserAnswer answer) {
        if (!Objects.equals(thread, answer.getThread())) {
            LOGGER.warn("Answer doesn't belong to the thread");
            throw new IllegalArgumentException("Answer doesn't belong to the thread");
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
    @Transactional
    public UserThreadReport reportUserThread(final User user, final UserThread reportedThread,
            final String reportReason) {
        LOGGER.debug("Creating report by user {} to {}", user, reportedThread);
        UserThreadReport r = userThreadDao.reportUserThread(user, reportedThread, reportReason);
        LOGGER.info("Reported thread {}", r.getId());
        return r;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for all thread reports for user {}.", user);
        return userThreadDao.getThreadReportsToUserPaginated(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public UserThreadReport getThreadReportById(final long reportId) {
        LOGGER.debug("Searching for thread report with id {}", reportId);
        return userThreadDao.findThreadReport(reportId);
    }

    @Override
    @Transactional
    public void setReportStatus(UserThreadReport userThreadReport, ReportStatus status) {
        try {
            LOGGER.debug("Setting thread report {} status to {}", userThreadReport, status);
            userThreadDao.setReportStatus(userThreadReport, status);
            LOGGER.info("Set report {} to user {}", userThreadReport.getId(), status);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid report status", e);
            throw new IllegalArgumentException("Invalid report status");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedCreatedAtAsc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order createdAt ASC");
        return userThreadDao.getPaginatedCreatedAtAsc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedCreatedAtDesc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order createdAt DESC");
        return userThreadDao.getPaginatedCreatedAtDesc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedAnswerCountAsc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order answerCount ASC");
        return userThreadDao.getPaginatedAnswerCountAsc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedAnswerCountDesc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order answerCount DESC");
        return userThreadDao.getPaginatedAnswerCountDesc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedHasSolutionAsc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order correct answer ASC");
        return userThreadDao.getPaginatedHasSolutionAsc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getPaginatedHasSolutionDesc(final int pageNum, final int pageSize) {
        LOGGER.debug("Getting all threads paginated > order correct answer DESC");
        return userThreadDao.getPaginatedHasSolutionDesc(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order createdAt ASC");
        return userThreadDao.getByCommunityPaginatedCreatedAtAsc(pageNum, pageSize, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order createdAt DESC");
        return userThreadDao.getByCommunityPaginatedCreatedAtDesc(pageNum, pageSize, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order answerCount ASC");
        return userThreadDao.getByCommunityPaginatedAnswerCountAsc(pageNum, pageSize, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order answerCount DESC");
        return userThreadDao.getByCommunityPaginatedAnswerCountDesc(pageNum, pageSize, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedHasSolutionAsc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order correct answer ASC");
        return userThreadDao.getByCommunityPaginatedHasSolutionAsc(pageNum, pageSize, community);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> getByCommunityPaginatedHasSolutionDesc(final int pageNum, final int pageSize, Community community) {
        LOGGER.debug("Getting all threads paginated in community > order correct answer DESC");
        return userThreadDao.getByCommunityPaginatedHasSolutionDesc(pageNum, pageSize, community);
    }


    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order createdAt ASC", user);
        return userThreadDao.findByUserPaginatedCreatedAtAsc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order createdAt DESC", user);
        return userThreadDao.findByUserPaginatedCreatedAtDesc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order answerCount ASC", user);
        return userThreadDao.findByUserPaginatedAnswerCountAsc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order answerCount DESC", user);
        return userThreadDao.findByUserPaginatedAnswerCountDesc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedHasSolutionAsc(final User user, final int pageNum,
                                                                    final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order correct answer ASC", user);
        return userThreadDao.findByUserPaginatedHasSolutionAsc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByUserPaginatedHasSolutionDesc(final User user, final int pageNum,
                                                                     final int pageSize) {
        LOGGER.debug("Searching for threads by user {} > order correct answer DESC", user);
        return userThreadDao.findByUserPaginatedHasSolutionDesc(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedCreatedAtAsc(final List<Tag> tags, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order createdAt ASC", tags);
        return userThreadDao.findByTagsIdsPaginatedCreatedAtAsc(tags.stream().map(Tag::getId)
                .toList(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedCreatedAtDesc(final List<Tag> tags, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order createdAt DESC", tags);
        return userThreadDao.findByTagsIdsPaginatedCreatedAtDesc(tags.stream().map(Tag::getId)
                .toList(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedAnswerCountAsc(final List<Tag> tags, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order answerCount ASC", tags);
        return userThreadDao.findByTagsIdsPaginatedAnswerCountAsc(tags.stream().map(Tag::getId)
                .toList(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedAnswerCountDesc(final List<Tag> tags, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order answerCount DESC", tags);
        return userThreadDao.findByTagsIdsPaginatedAnswerCountDesc(tags.stream().map(Tag::getId).toList(), pageNum,
                pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedHasSolutionAsc(final List<Tag> tags, final int pageNum,
                                                                    final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order correct answer ASC", tags);
        return userThreadDao.findByTagsIdsPaginatedHasSolutionAsc(tags.stream().map(Tag::getId)
                .toList(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThread> findByTagsPaginatedHasSolutionDesc(final List<Tag> tags, final int pageNum,
                                                                     final int pageSize) {
        LOGGER.debug("Searching for threads with tags {} > order correct answer DESC", tags);
        return userThreadDao.findByTagsIdsPaginatedHasSolutionDesc(tags.stream().map(Tag::getId).toList(), pageNum,
                pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all open thread reports.");
        return userThreadDao.getOpenThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all approved thread reports.");
        return userThreadDao.getApprovedThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all rejected thread reports.");
        return userThreadDao.getRejectedThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all thread reports.");
        return userThreadDao.getAllThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    public UserThread getRandomThread() {
        LOGGER.debug("Searching for a random thread.");
        return userThreadDao.getRandomThread();
    }
}
