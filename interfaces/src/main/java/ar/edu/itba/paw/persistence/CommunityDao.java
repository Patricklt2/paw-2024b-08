package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Community;

public interface CommunityDao {

    Community findByName(String community);
}
