package ar.edu.itba.paw.services;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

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

    private static final int DOWNSCALED_FACTOR = 4;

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
    @Transactional(readOnly = true)
    public Image getById(final long id) {
        final Image image = findById(id);
        if (image == null) {
            throw new NotFoundException("Image");
        }
        return image;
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

    @Override
    public byte[] downscale(final byte[] bytes) {
        final String signature = String.format("%02X%02X%02X%02X", bytes[0], bytes[1], bytes[2], bytes[3]);

        // If GIF, don't downscale, otherwise the animation will be lost
        if (signature.equals("47494638")) {
            return bytes;
        }

        try {
            final InputStream input = new ByteArrayInputStream(bytes);
            final ByteArrayOutputStream output = new ByteArrayOutputStream();

            final BufferedImage resized = downscaleImage(ImageIO.read(input));

            ImageIO.write(resized, "png", output);
            return output.toByteArray();
        } catch (IOException e) {
            LOGGER.error("Failed to downscale image", e);
            throw new IllegalStateException("Failed to downscale image", e);
        }
    }

    private static BufferedImage downscaleImage(final BufferedImage image) {
        final int w = image.getWidth() / DOWNSCALED_FACTOR;
        final int h = image.getHeight() / DOWNSCALED_FACTOR;

        final java.awt.Image scaled = image.getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH);
        final BufferedImage resized = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        resized.getGraphics().drawImage(scaled, 0, 0, null);
        return resized;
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
