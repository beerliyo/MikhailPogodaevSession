package com.pogodaevmikhail.courseplatform.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PogodaevMikhailReviewRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    private String comment;
}
