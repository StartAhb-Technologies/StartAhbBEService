package com.example.Start_up_crm_client_service.storage;

import com.example.Start_up_crm_client_service.exception.PolicyStorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * Handles PHYSICAL storage of policy document files on the local file system
 * ("manual" storage as requested) — completely independent of the database
 * and of any existing HR module code.
 *
 * Storage root is configurable via policy.storage.location (see application.yml).
 * The folder is created automatically on startup if it does not already exist.
 */
@Slf4j
@Component
public class PolicyFileStorageService {

    @Value("${policy.storage.location:./policy-storage}")
    private String storageLocation;

    @Value("${policy.storage.max-file-size-mb:20}")
    private long maxFileSizeMb;

    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "png", "jpg", "jpeg"
    );

    private Path resolveStorageRoot() {
        Path root = Paths.get(storageLocation).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            log.error("Unable to initialize policy storage directory at {}", root, e);
            throw new PolicyStorageException("Unable to initialize policy document storage location", e);
        }
        return root;
    }

    /**
     * Validates and persists the uploaded file to disk.
     * Returns the unique stored file name (not the original name).
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new PolicyStorageException("Cannot upload an empty file");
        }

        long maxBytes = maxFileSizeMb * 1024L * 1024L;
        if (file.getSize() > maxBytes) {
            throw new PolicyStorageException("File exceeds maximum allowed size of " + maxFileSizeMb + "MB");
        }

        String originalFileName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "" : file.getOriginalFilename());

        if (originalFileName.isBlank()) {
            throw new PolicyStorageException("Uploaded file must have a valid file name");
        }

        if (originalFileName.contains("..")) {
            throw new PolicyStorageException("Invalid file path in file name: " + originalFileName);
        }

        String extension = getExtension(originalFileName);
        if (extension.isBlank() || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new PolicyStorageException(
                    "Unsupported file type '" + extension + "'. Allowed types: " + ALLOWED_EXTENSIONS);
        }

        Path root = resolveStorageRoot();
        String storedFileName = UUID.randomUUID() + "." + extension.toLowerCase();
        Path targetPath = root.resolve(storedFileName).normalize();

        if (!targetPath.getParent().equals(root)) {
            throw new PolicyStorageException("Invalid destination path for uploaded file");
        }

        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath);
        } catch (IOException e) {
            log.error("Failed to store policy file {}", storedFileName, e);
            throw new PolicyStorageException("Failed to store uploaded file", e);
        }

        return storedFileName;
    }

    /**
     * Loads a stored file as a streamable Resource for viewing/downloading.
     */
    public Resource loadAsResource(String storedFileName) {
        try {
            Path root = resolveStorageRoot();
            Path filePath = root.resolve(storedFileName).normalize();

            if (!filePath.getParent().equals(root)) {
                throw new PolicyStorageException("Invalid file reference");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                log.warn("Policy document file missing or unreadable on disk: {}", filePath);
                throw new PolicyStorageException("Policy document file is unavailable");
            }

            return resource;
        } catch (MalformedURLException e) {
            log.error("Malformed file reference for stored file {}", storedFileName, e);
            throw new PolicyStorageException("Unable to load policy document file", e);
        }
    }

    /**
     * Deletes a file from disk. Failures are logged but not thrown, so a DB
     * record removal is never blocked by an already-missing physical file.
     */
    public void delete(String storedFileName) {
        try {
            Path root = resolveStorageRoot();
            Path filePath = root.resolve(storedFileName).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Failed to delete policy file {} from disk", storedFileName, e);
        }
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1 || dotIndex == fileName.length() - 1) ? "" : fileName.substring(dotIndex + 1);
    }
}
