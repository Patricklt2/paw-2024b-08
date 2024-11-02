package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

@Repository
public class CommunityJdbcDao implements CommunityDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Community findByName(String community){
        try {
            return em.createQuery("FROM Community WHERE community = :community", Community.class)
                    .setParameter("community", community)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
