package com.college.placement.service;

import com.college.placement.exception.BusinessRuleException;
import com.college.placement.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".doc", ".docx");
    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload.resume-dir:uploads/resumes}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize resume upload directory.", ex);
        }
    }

    public String storeResume(MultipartFile file, Long studentId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Please choose a resume file to upload.");
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename().trim() : "";
        String lower = originalName.toLowerCase();
        String extension = "";
        int dotIdx = lower.lastIndexOf('.');
        if (dotIdx >= 0) {
            extension = lower.substring(dotIdx);
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessRuleException("Only PDF, DOC, and DOCX resume files are allowed.");
        }

        String storedFilename = "student-" + studentId + "-" + UUID.randomUUID() + extension;
        Path targetPath = this.uploadDir.resolve(storedFilename).normalize();
        if (!targetPath.startsWith(this.uploadDir)) {
            throw new BusinessRuleException("Invalid file path.");
        }

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/files/resumes/" + storedFilename;
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to store resume file: " + ex.getMessage());
        }
    }

    public Resource loadResume(String filename) {
        try {
            Path filePath = this.uploadDir.resolve(filename).normalize();
            if (!filePath.startsWith(this.uploadDir) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("Resume file not found: " + filename);
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file is not readable: " + filename);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Invalid resume path: " + filename);
        }
    }
}
