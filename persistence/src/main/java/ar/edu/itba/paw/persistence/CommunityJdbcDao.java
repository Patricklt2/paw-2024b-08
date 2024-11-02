package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.util.HashSet;
import java.util.List;

@Repository
public class CommunityJdbcDao implements CommunityDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Community create(final User creator, final String community, final Image image, final List<Tag> tags){
        final Community c = new Community(creator, image, community, new HashSet<Tag>(tags));

        try {
            em.persist(c);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Community already exists", e);
        }

        em.flush();
        return em.find(Community.class, c.getId());
    }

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
