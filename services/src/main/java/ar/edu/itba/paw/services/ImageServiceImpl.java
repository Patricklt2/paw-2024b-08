package ar.edu.itba.paw.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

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
            Arrays.asList("FFD8FFE0", "FFD8FFE1", "FFD8FFE2", "89504E47", "47494638"));

    private final ImageDao imageDao;

    public ImageServiceImpl(final ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    @Override
    @Transactional
    public Image create(final byte[] image) {
        if (!validImageType(image)) {
            throw new InvalidAttachmentTypeException("Unsupported image format");
        }

        return imageDao.create(image);
    }

    @Override
    @Cacheable("images")
    @Transactional(readOnly = true)
    public Optional<Image> findById(final long id) {
        return imageDao.findById(id);
    }

    @Override
    @Transactional
    public void delete(final long id) {
        try {
            imageDao.delete(id);
        } catch (InvalidEntryException e) {
            throw new NotFoundException("Image", e);
        }
    }

    private static boolean validImageType(final byte[] data) {
        if (data == null || data.length < 4) {
            return false;
        }

        // Convert the first few bytes to hexadecimal
        String fileSignature = String.format("%02X%02X%02X%02X", data[0], data[1], data[2], data[3]);
        return validMagicNumbers.contains(fileSignature);
    }
}
