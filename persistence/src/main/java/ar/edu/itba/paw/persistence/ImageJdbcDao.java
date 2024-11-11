package ar.edu.itba.paw.persistence;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;

import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class ImageJdbcDao implements ImageDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Image create(final byte[] content) {
        final Image image = new Image(content);

        try {
            em.persist(image);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Persistence Error", e);
        }

        return image;
    }

    @Override
    public Image find(final long id) {
        return em.find(Image.class, id);
    }

    @Override
    public void delete(final Image image) {
        try {
            em.remove(em.contains(image) ? image : em.merge(image));
            em.flush();
        } catch (final PersistenceException e) {
            throw new InvalidEntryException("Image is still in use", e);
        }
    }
}
