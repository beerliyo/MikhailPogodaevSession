package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailCourseRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailCourseResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailCourse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailBadRequestException;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailCourseRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailCourseService {

    private final PogodaevMikhailCourseRepository courseRepository;
    private final PogodaevMikhailUserRepository userRepository;
    private final PogodaevMikhailEmailService emailService;

    @Transactional
    public PogodaevMikhailCourseResponse create(PogodaevMikhailCourseRequest request, String username) {
        log.info("Creating course '{}' by user '{}'", request.getTitle(), username);

        PogodaevMikhailUser instructor = userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username));

        PogodaevMikhailCourse course = PogodaevMikhailCourse.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(parseCategory(request.getCategory()))
                .level(parseLevel(request.getLevel()))
                .isPublished(request.getIsPublished() != null ? request.getIsPublished() : false)
                .instructor(instructor)
                .build();

        PogodaevMikhailCourse saved = courseRepository.save(course);

        if (Boolean.TRUE.equals(saved.getIsPublished())) {
            emailService.sendCoursePublishedNotification(instructor.getEmail(), saved.getTitle());
        }

        log.info("Course created with id: {}", saved.getId());
        return toResponse(saved);
    }

    public Page<PogodaevMikhailCourseResponse> getAllPublished(
            String search, String category, String level,
            int page, int size, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PogodaevMikhailCourse.Category cat = category != null ? parseCategory(category) : null;
        PogodaevMikhailCourse.Level lvl = level != null ? parseLevel(level) : null;

        return courseRepository.findAllWithFilters(search, cat, lvl, pageable)
                .map(this::toResponse);
    }

    public PogodaevMikhailCourseResponse getById(Long id) {
        PogodaevMikhailCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + id));
        return toResponse(course);
    }

    @Transactional
    public PogodaevMikhailCourseResponse update(Long id, PogodaevMikhailCourseRequest request, String username) {
        PogodaevMikhailCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + id));

        if (!course.getInstructor().getUsername().equals(username)) {
            throw new PogodaevMikhailBadRequestException("You are not the instructor of this course");
        }

        boolean wasUnpublished = !Boolean.TRUE.equals(course.getIsPublished());

        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getPrice() != null) course.setPrice(request.getPrice());
        if (request.getCategory() != null) course.setCategory(parseCategory(request.getCategory()));
        if (request.getLevel() != null) course.setLevel(parseLevel(request.getLevel()));
        if (request.getIsPublished() != null) {
            if (wasUnpublished && request.getIsPublished()) {
                emailService.sendCoursePublishedNotification(course.getInstructor().getEmail(), course.getTitle());
            }
            course.setIsPublished(request.getIsPublished());
        }

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void delete(Long id, String username) {
        PogodaevMikhailCourse course = courseRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + id));

        if (!course.getInstructor().getUsername().equals(username)) {
            throw new PogodaevMikhailBadRequestException("You are not the instructor of this course");
        }

        courseRepository.delete(course);
        log.info("Course deleted: {}", id);
    }

    public List<PogodaevMikhailCourseResponse> getByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PogodaevMikhailCourseResponse toResponse(PogodaevMikhailCourse course) {
        Double avgRating = null;
        try {
            avgRating = course.getReviews().stream()
                    .mapToInt(r -> r.getRating())
                    .average()
                    .orElse(0.0);
        } catch (Exception ignored) {}

        return PogodaevMikhailCourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .price(course.getPrice())
                .category(course.getCategory() != null ? course.getCategory().name() : null)
                .level(course.getLevel() != null ? course.getLevel().name() : null)
                .thumbnailUrl(course.getThumbnailUrl())
                .isPublished(course.getIsPublished())
                .instructorId(course.getInstructor().getId())
                .instructorName(course.getInstructor().getUsername())
                .lessonCount(course.getLessons().size())
                .enrollmentCount(course.getEnrollments().size())
                .averageRating(avgRating)
                .createdAt(course.getCreatedAt())
                .build();
    }

    private PogodaevMikhailCourse.Category parseCategory(String cat) {
        try {
            return cat != null ? PogodaevMikhailCourse.Category.valueOf(cat.toUpperCase()) : null;
        } catch (IllegalArgumentException e) {
            return PogodaevMikhailCourse.Category.OTHER;
        }
    }

    private PogodaevMikhailCourse.Level parseLevel(String level) {
        try {
            return level != null ? PogodaevMikhailCourse.Level.valueOf(level.toUpperCase()) : null;
        } catch (IllegalArgumentException e) {
            return PogodaevMikhailCourse.Level.BEGINNER;
        }
    }
}
