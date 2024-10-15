package ar.edu.itba.paw.persistence;

import java.util.Optional;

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
        return image;
    }

    @Override
    public Optional<Image> findById(final long id) {
        return Optional.ofNullable(em.find(Image.class, id));
    }

    @Override
    public void delete(final long id) {
        final Image image = em.find(Image.class, id);
        try {
            em.remove(image);
        } catch (final DataIntegrityViolationException e) {
            throw new InvalidEntryException("Image is still in use", e);
        }
    }
}
