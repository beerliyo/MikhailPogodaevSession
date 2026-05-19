package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PogodaevMikhailLessonResponse {
    private Long id;
    private String title;
    private String content;
    private String videoUrl;
    private Integer orderIndex;
    private Integer durationMinutes;
    private Boolean isFree;
    private Long courseId;
    private String courseTitle;
    private LocalDateTime createdAt;
}
