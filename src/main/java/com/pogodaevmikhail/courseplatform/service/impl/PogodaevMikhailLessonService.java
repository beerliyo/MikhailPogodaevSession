package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailLessonRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailLessonResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailCourse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailLesson;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailCourseRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailLessonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailLessonService {

    private final PogodaevMikhailLessonRepository lessonRepository;
    private final PogodaevMikhailCourseRepository courseRepository;

    @Transactional
    public PogodaevMikhailLessonResponse create(PogodaevMikhailLessonRequest request) {
        PogodaevMikhailCourse course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + request.getCourseId()));

        PogodaevMikhailLesson lesson = PogodaevMikhailLesson.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .videoUrl(request.getVideoUrl())
                .orderIndex(request.getOrderIndex())
                .durationMinutes(request.getDurationMinutes())
                .isFree(request.getIsFree() != null ? request.getIsFree() : false)
                .course(course)
                .build();

        return toResponse(lessonRepository.save(lesson));
    }

    public List<PogodaevMikhailLessonResponse> getByCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PogodaevMikhailLessonResponse getById(Long id) {
        return toResponse(lessonRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Lesson not found: " + id)));
    }

    @Transactional
    public PogodaevMikhailLessonResponse update(Long id, PogodaevMikhailLessonRequest request) {
        PogodaevMikhailLesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Lesson not found: " + id));

        if (request.getTitle() != null) lesson.setTitle(request.getTitle());
        if (request.getContent() != null) lesson.setContent(request.getContent());
        if (request.getVideoUrl() != null) lesson.setVideoUrl(request.getVideoUrl());
        if (request.getOrderIndex() != null) lesson.setOrderIndex(request.getOrderIndex());
        if (request.getDurationMinutes() != null) lesson.setDurationMinutes(request.getDurationMinutes());
        if (request.getIsFree() != null) lesson.setIsFree(request.getIsFree());

        return toResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public void delete(Long id) {
        lessonRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Lesson not found: " + id));
        lessonRepository.deleteById(id);
    }

    public List<PogodaevMikhailLessonResponse> getAll() {
        return lessonRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PogodaevMikhailLessonResponse toResponse(PogodaevMikhailLesson lesson) {
        return PogodaevMikhailLessonResponse.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .content(lesson.getContent())
                .videoUrl(lesson.getVideoUrl())
                .orderIndex(lesson.getOrderIndex())
                .durationMinutes(lesson.getDurationMinutes())
                .isFree(lesson.getIsFree())
                .courseId(lesson.getCourse().getId())
                .courseTitle(lesson.getCourse().getTitle())
                .createdAt(lesson.getCreatedAt())
                .build();
    }
}
