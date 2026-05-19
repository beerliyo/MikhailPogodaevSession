package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PogodaevMikhailEnrollmentResponse {
    private Long id;
    private Long studentId;
    private String studentUsername;
    private Long courseId;
    private String courseTitle;
    private String status;
    private Integer progressPercent;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
}
