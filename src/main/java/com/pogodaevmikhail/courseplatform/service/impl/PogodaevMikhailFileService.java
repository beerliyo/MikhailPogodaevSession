package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailFileResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailFileEntity;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailBadRequestException;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailFileRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailUserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailFileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final PogodaevMikhailFileRepository fileRepository;
    private final PogodaevMikhailUserRepository userRepository;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public PogodaevMikhailFileResponse upload(MultipartFile file, String username) {
        if (file.isEmpty()) {
            throw new PogodaevMikhailBadRequestException("File is empty");
        }

        PogodaevMikhailUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username));

        String originalName = file.getOriginalFilename();
        String storedName = UUID.randomUUID() + "_" + originalName;
        Path filePath = Paths.get(uploadDir).resolve(storedName);

        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File uploaded: {} by user: {}", storedName, username);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }

        PogodaevMikhailFileEntity entity = PogodaevMikhailFileEntity.builder()
                .originalName(originalName)
                .storedName(storedName)
                .filePath(filePath.toString())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .uploadedBy(user)
                .build();

        PogodaevMikhailFileEntity saved = fileRepository.save(entity);

        // Async post-processing
        processFileAsync(saved.getId());

        return toResponse(saved);
    }

    @Async
    public CompletableFuture<Void> processFileAsync(Long fileId) {
        log.info("Async processing file with id: {}", fileId);
        try {
            Thread.sleep(100); // simulate processing
            log.info("Async file processing complete for id: {}", fileId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(null);
    }

    public Resource download(Long fileId) {
        PogodaevMikhailFileEntity entity = fileRepository.findById(fileId)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("File not found: " + fileId));

        try {
            Path path = Paths.get(entity.getFilePath());
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists()) {
                throw new PogodaevMikhailResourceNotFoundException("File not found on disk: " + entity.getStoredName());
            }

            log.info("File downloaded: {}", entity.getOriginalName());
            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read file: " + e.getMessage());
        }
    }

    public PogodaevMikhailFileEntity getEntityById(Long fileId) {
        return fileRepository.findById(fileId)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("File not found: " + fileId));
    }

    private PogodaevMikhailFileResponse toResponse(PogodaevMikhailFileEntity f) {
        return PogodaevMikhailFileResponse.builder()
                .id(f.getId())
                .originalName(f.getOriginalName())
                .storedName(f.getStoredName())
                .contentType(f.getContentType())
                .fileSize(f.getFileSize())
                .downloadUrl("/api/files/" + f.getId() + "/download")
                .uploadedAt(f.getUploadedAt())
                .build();
    }
}
