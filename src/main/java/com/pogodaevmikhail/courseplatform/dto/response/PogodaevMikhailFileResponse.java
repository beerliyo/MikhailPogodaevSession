package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PogodaevMikhailFileResponse {
    private Long id;
    private String originalName;
    private String storedName;
    private String contentType;
    private Long fileSize;
    private String downloadUrl;
    private LocalDateTime uploadedAt;
}
