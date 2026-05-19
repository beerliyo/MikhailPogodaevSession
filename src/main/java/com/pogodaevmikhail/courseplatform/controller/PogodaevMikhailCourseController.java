package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailCourseRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailCourseResponse;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailCourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Courses", description = "Course management endpoints")
public class PogodaevMikhailCourseController {

    private final PogodaevMikhailCourseService courseService;

    @GetMapping
    @Operation(summary = "Get all published courses with search, filter, pagination, sorting")
    public ResponseEntity<Page<PogodaevMikhailCourseResponse>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(courseService.getAllPublished(search, category, level, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID")
    public ResponseEntity<PogodaevMikhailCourseResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getById(id));
    }

    @GetMapping("/instructor/{instructorId}")
    @Operation(summary = "Get courses by instructor ID")
    public ResponseEntity<List<PogodaevMikhailCourseResponse>> getByInstructor(@PathVariable Long instructorId) {
        return ResponseEntity.ok(courseService.getByInstructor(instructorId));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Create a new course")
    public ResponseEntity<PogodaevMikhailCourseResponse> create(
            @Valid @RequestBody PogodaevMikhailCourseRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.create(request, userDetails.getUsername()));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Update a course")
    public ResponseEntity<PogodaevMikhailCourseResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PogodaevMikhailCourseRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(courseService.update(id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Delete a course")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        courseService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
