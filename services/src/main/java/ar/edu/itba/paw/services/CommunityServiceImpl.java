package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.persistence.CommunityDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunityServiceImpl implements CommunityService {
    private final CommunityDao communityDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(CommunityServiceImpl.class);

    public CommunityServiceImpl(CommunityDao communityDao) {
        this.communityDao = communityDao;
    }

    @Override
    @Transactional
    public Community findByName(String community){
        return communityDao.findByName(community);
    }
}
