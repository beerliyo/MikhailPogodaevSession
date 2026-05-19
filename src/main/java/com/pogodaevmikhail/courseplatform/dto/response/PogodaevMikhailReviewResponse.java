package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PogodaevMikhailReviewResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private Long authorId;
    private String authorUsername;
    private Long courseId;
    private String courseTitle;
    private LocalDateTime createdAt;
}
