package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailFileResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailFileEntity;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload and download endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PogodaevMikhailFileController {

    private final PogodaevMikhailFileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file")
    public ResponseEntity<PogodaevMikhailFileResponse> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(fileService.upload(file, userDetails.getUsername()));
    }

    @GetMapping("/{fileId}/download")
    @Operation(summary = "Download a file by ID")
    public ResponseEntity<Resource> download(@PathVariable Long fileId) {
        Resource resource = fileService.download(fileId);
        PogodaevMikhailFileEntity entity = fileService.getEntityById(fileId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        entity.getContentType() != null ? entity.getContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + entity.getOriginalName() + "\"")
                .body(resource);
    }
}
