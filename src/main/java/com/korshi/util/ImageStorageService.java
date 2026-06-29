package com.korshi.util;

import com.korshi.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Validates and persists item photo uploads to disk outside the deployed
 * WAR (so files survive redeployments), exposing them under {@code /uploads/**}.
 */
public class ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(ImageStorageService.class);

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final Path uploadDir;
    private final long maxFileSizeBytes;

    public ImageStorageService(String uploadDir, long maxFileSizeBytes) {
        this.uploadDir = Paths.get(uploadDir);
        this.maxFileSizeBytes = maxFileSizeBytes;
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create upload directory: " + uploadDir, e);
        }
    }

    /**
     * Validates the uploaded file's extension, MIME type, and size, then
     * stores it under a generated name.
     *
     * @return the public path (e.g. {@code /uploads/<uuid>.jpg}) to store on the item
     * @throws ServiceException if the file fails any validation check
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new ServiceException("Image is too large (max " + (maxFileSizeBytes / 1024 / 1024) + " MB)");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ServiceException("Unsupported image type. Use JPG, PNG, or WEBP.");
        }
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ServiceException("Unsupported file extension. Use .jpg, .png, or .webp");
        }

        String generatedName = UUID.randomUUID() + "." + extension;
        Path target = uploadDir.resolve(generatedName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new ServiceException("Invalid file name");
        }
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to store uploaded image", e);
            throw new ServiceException("Failed to store the uploaded image", e);
        }
        return "/uploads/" + generatedName;
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
