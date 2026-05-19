package com.pogodaevmikhail.courseplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PogodaevMikhailLessonRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String content;
    private String videoUrl;
    private Integer orderIndex;
    private Integer durationMinutes;
    private Boolean isFree;

    @NotNull(message = "Course ID is required")
    private Long courseId;
}
