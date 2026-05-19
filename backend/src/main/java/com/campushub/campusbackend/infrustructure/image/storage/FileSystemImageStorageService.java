package com.campushub.campusbackend.infrustructure.image.storage;

import com.campushub.campusbackend.domain.image.model.Image;
import com.campushub.campusbackend.domain.image.service.ImageStorageService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 基于本地文件系统的图片存储服务。
 */
@Service
public class FileSystemImageStorageService implements ImageStorageService {
    private final Path storageDirectory;
    private final String publicBaseUrl;

    public FileSystemImageStorageService(
        @Value("${app.image.storage-dir:./uploads/images}") String storageDir,
        @Value("${app.image.public-base-url:/uploads/images}") String publicBaseUrl
    ) {
        this.storageDirectory = Paths.get(Objects.requireNonNull(storageDir, "storageDir cannot be null")).toAbsolutePath().normalize();
        this.publicBaseUrl = normalizePublicBaseUrl(publicBaseUrl);
        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException ex) {
            throw new IllegalStateException("failed to create image storage directory", ex);
        }
    }

    public String store(String fileName, String mimeType, byte[] content) {
        Objects.requireNonNull(content, "content cannot be null");
        String storedFileName = buildStoredFileName(fileName, mimeType);
        Path target = storageDirectory.resolve(storedFileName).normalize();
        try {
            Files.write(target, content);
        } catch (IOException ex) {
            throw new IllegalStateException("failed to store image file", ex);
        }
        return publicBaseUrl + "/" + storedFileName;
    }

    public void delete(Image image) {
        if (image == null || image.getUrl() == null || image.getUrl().isBlank()) {
            return;
        }
        Path target = resolvePathFromUrl(image.getUrl());
        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            throw new IllegalStateException("failed to delete image file", ex);
        }
    }

    private Path resolvePathFromUrl(String url) {
        String fileName = extractFileName(url);
        return storageDirectory.resolve(fileName).normalize();
    }

    private String extractFileName(String url) {
        String normalized = url.trim();
        int queryIndex = normalized.indexOf('?');
        if (queryIndex >= 0) {
            normalized = normalized.substring(0, queryIndex);
        }
        int slashIndex = normalized.lastIndexOf('/');
        return slashIndex >= 0 ? normalized.substring(slashIndex + 1) : normalized;
    }

    private String buildStoredFileName(String fileName, String mimeType) {
        String extension = resolveExtension(fileName, mimeType);
        return UUID.randomUUID() + "." + extension;
    }

    private String resolveExtension(String fileName, String mimeType) {
        String normalizedMimeType = mimeType == null ? "" : mimeType.toLowerCase(Locale.ROOT).trim();
        if (normalizedMimeType.equals("image/jpeg") || normalizedMimeType.equals("image/jpg")) {
            return "jpg";
        }
        if (normalizedMimeType.equals("image/png")) {
            return "png";
        }
        if (normalizedMimeType.equals("image/gif")) {
            return "gif";
        }
        if (normalizedMimeType.equals("image/webp")) {
            return "webp";
        }
        if (normalizedMimeType.equals("image/bmp")) {
            return "bmp";
        }
        if (normalizedMimeType.equals("image/svg+xml")) {
            return "svg";
        }
        String candidate = sanitizeFileName(fileName);
        int dotIndex = candidate.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < candidate.length() - 1) {
            return candidate.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        }
        return "img";
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "image";
        }
        String normalized = fileName.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        String baseName = lastSlash >= 0 ? normalized.substring(lastSlash + 1) : normalized;
        return baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String normalizePublicBaseUrl(String baseUrl) {
        String value = Objects.requireNonNull(baseUrl, "publicBaseUrl cannot be null").trim();
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
