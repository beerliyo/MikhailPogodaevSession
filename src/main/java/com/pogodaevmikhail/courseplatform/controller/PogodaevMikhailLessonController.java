package com.pogodaevmikhail.courseplatform.controller;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailLessonRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailLessonResponse;
import com.pogodaevmikhail.courseplatform.service.impl.PogodaevMikhailLessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
@Tag(name = "Lessons", description = "Lesson management endpoints")
public class PogodaevMikhailLessonController {

    private final PogodaevMikhailLessonService lessonService;

    @GetMapping
    @Operation(summary = "Get all lessons")
    public ResponseEntity<List<PogodaevMikhailLessonResponse>> getAll() {
        return ResponseEntity.ok(lessonService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lesson by ID")
    public ResponseEntity<PogodaevMikhailLessonResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getById(id));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get lessons by course ID")
    public ResponseEntity<List<PogodaevMikhailLessonResponse>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(lessonService.getByCourse(courseId));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Create a lesson")
    public ResponseEntity<PogodaevMikhailLessonResponse> create(@Valid @RequestBody PogodaevMikhailLessonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.create(request));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Update a lesson")
    public ResponseEntity<PogodaevMikhailLessonResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PogodaevMikhailLessonRequest request
    ) {
        return ResponseEntity.ok(lessonService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Operation(summary = "Delete a lesson")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lessonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
