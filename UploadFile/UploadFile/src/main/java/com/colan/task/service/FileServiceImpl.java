package com.colan.task.service;

import com.colan.task.exception.FileStorageException;
import com.colan.task.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private final Path uploadDir;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "png", "jpg");

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

    public FileServiceImpl(@Value("${file.upload-dir:uploads}") String uploadDir) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
        System.out.println("Upload directory: " + this.uploadDir.toString()); // <--- add this

    }

    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new FileStorageException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileStorageException("File size exceeds maximum allowed (5 MB)");
        }

        // Clean filename
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new FileStorageException("Invalid file name");
        }

        // Validate extension
        String extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new FileStorageException("Invalid file type. Allowed: " + ALLOWED_EXTENSIONS);
        }

        // Generate unique name
        String storedFileName = UUID.randomUUID() + "." + extension;

        // Save file
        Path targetLocation = uploadDir.resolve(storedFileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return storedFileName;
    }

    @Override
    public Resource downloadFile(String filename) throws IOException {
        Path filePath = uploadDir.resolve(filename).normalize();
        if (!Files.exists(filePath)) {
            throw new FileStorageException("File not found: " + filename);
        }
        return new FileSystemResource(filePath.toFile());
    }
}
