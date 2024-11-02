package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface CommunityService {

    Community create(final User creator, final String community, final byte[] image, final List<String> tags);

    Community findByName(String community);

    void setCommunityPicture(final Community community, final byte[] image);

    void joinUserToCommunity(final User user, final Community community);

    Pagination<Community> getAllCommunitiesPaginated(final int pageNum, final int pageSize);
}
