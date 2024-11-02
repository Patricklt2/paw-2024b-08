package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface CommunityService {

    Community create(final User creator, final String community, final List<byte[]> attachments, final List<String> tags);
    Community findByName(String community);

}
