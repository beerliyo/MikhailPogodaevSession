package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailReviewRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailReviewResponse;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Course review endpoints")
public class PogodaevMikhailReviewController {

    private final PogodaevMikhailReviewService reviewService;

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a review for a course")
    public ResponseEntity<PogodaevMikhailReviewResponse> create(
            @Valid @RequestBody PogodaevMikhailReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(request, userDetails.getUsername()));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get all reviews for a course")
    public ResponseEntity<List<PogodaevMikhailReviewResponse>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(reviewService.getByCourse(courseId));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a review")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        reviewService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
