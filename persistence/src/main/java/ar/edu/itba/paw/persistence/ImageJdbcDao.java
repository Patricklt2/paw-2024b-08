package ar.edu.itba.paw.persistence;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.dao.DataIntegrityViolationException;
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
        em.persist(image);
        em.flush();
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
        } catch (final DataIntegrityViolationException e) {
            throw new InvalidEntryException("Image is still in use", e);
        }
    }
}
