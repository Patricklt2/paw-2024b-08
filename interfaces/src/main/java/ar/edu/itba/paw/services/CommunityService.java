package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Community;

public interface CommunityService {

    Community findByName(String community);
}
