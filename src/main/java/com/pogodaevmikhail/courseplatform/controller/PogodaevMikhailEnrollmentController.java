package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailEnrollmentRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailEnrollmentResponse;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailEnrollmentService;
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
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Tag(name = "Enrollments", description = "Course enrollment endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PogodaevMikhailEnrollmentController {

    private final PogodaevMikhailEnrollmentService enrollmentService;

    @PostMapping
    @Operation(summary = "Enroll in a course")
    public ResponseEntity<PogodaevMikhailEnrollmentResponse> enroll(
            @Valid @RequestBody PogodaevMikhailEnrollmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(request, userDetails.getUsername()));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my enrollments")
    public ResponseEntity<List<PogodaevMikhailEnrollmentResponse>> getMyEnrollments(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(enrollmentService.getByCurrentUser(userDetails.getUsername()));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get enrollments by user ID")
    public ResponseEntity<List<PogodaevMikhailEnrollmentResponse>> getByStudent(@PathVariable Long userId) {
        return ResponseEntity.ok(enrollmentService.getByStudent(userId));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get enrollments by course ID")
    public ResponseEntity<List<PogodaevMikhailEnrollmentResponse>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getByCourse(courseId));
    }
}
