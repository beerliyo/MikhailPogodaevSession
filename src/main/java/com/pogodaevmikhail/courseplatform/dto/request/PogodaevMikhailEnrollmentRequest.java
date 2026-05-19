package com.pogodaevmikhail.courseplatform.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PogodaevMikhailEnrollmentRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;
}
