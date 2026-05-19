package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PogodaevMikhailCourseResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String category;
    private String level;
    private String thumbnailUrl;
    private Boolean isPublished;
    private String instructorName;
    private Long instructorId;
    private Integer lessonCount;
    private Integer enrollmentCount;
    private Double averageRating;
    private LocalDateTime createdAt;
}
