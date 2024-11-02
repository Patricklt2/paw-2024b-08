package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;

import java.util.List;

public interface CommunityDao {

    Community create(final User creator, final String community, final Image image, final List<Tag> tags);

    Community findByName(final String community);

    void setCommunityPicture(final Community community, final Image image);

    void joinUserToCommunity(final User user, final Community community);

    Pagination<Community> getAllCommunitiesPaginated(final int pageNum, final int pageSize);
}
