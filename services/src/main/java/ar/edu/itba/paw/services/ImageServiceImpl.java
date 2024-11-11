package ar.edu.itba.paw.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.persistence.ImageDao;

@Service
public class ImageServiceImpl implements ImageService {
    /**
     * List of valid magic numbers for image files (JPEG, PNG, GIF)
     */
    private static final List<String> validMagicNumbers = new ArrayList<>(
            Arrays.asList("FFD8FFE0", "FFD8FFE1", "FFD8FFE2", "89504E47", "47494638", "52494646"));

    private final ImageDao imageDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);

    public ImageServiceImpl(final ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @Override
    @Transactional
    public Image create(final byte[] image) {
        if (!validImageType(image)) {
            LOGGER.warn("Unsupported image format");
            throw new InvalidAttachmentTypeException("Unsupported image format");
        }

        Image output = imageDao.create(image);
        LOGGER.info("Created image with id {}", output.getId());
        return output;
    }

    @Override
    @Cacheable("images")
    @Transactional(readOnly = true)
    public Image findById(final long id) {
        LOGGER.debug("Retrieving image with id {}", id);
        return imageDao.find(id);
    }

    @Override
    @Transactional
    public void delete(final long id) {
        final Image image = findById(id);

        if (image == null) {
            LOGGER.warn("Image with id {} not found", id);
            throw new NotFoundException("Image", null);
        }

        try {
            imageDao.delete(image);
            LOGGER.info("Deleted image with id {}", id);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Image with id {} not found", id);
            throw new NotFoundException("Image", e);
        }
    }

    private static boolean validImageType(final byte[] data) {
        if (data == null || data.length < 4) {
            return false;
        }

        // Convert the first few bytes to hexadecimal
        String fileSignature = String.format("%02X%02X%02X%02X", data[0], data[1], data[2], data[3]);
        LOGGER.debug("File signature {}", fileSignature);
        return validMagicNumbers.contains(fileSignature);
    }
}
