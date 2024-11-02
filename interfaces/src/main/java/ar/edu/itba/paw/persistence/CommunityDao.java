package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface CommunityDao {

    Community create(final User creator, final String community, final Image image, final List<Tag> tags);

    Community findByName(final String community);
}
