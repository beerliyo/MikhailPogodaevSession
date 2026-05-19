package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailEnrollmentRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailEnrollmentResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailCourse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailEnrollment;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailBadRequestException;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailCourseRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailEnrollmentRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailEnrollmentService {

    private final PogodaevMikhailEnrollmentRepository enrollmentRepository;
    private final PogodaevMikhailUserRepository userRepository;
    private final PogodaevMikhailCourseRepository courseRepository;
    private final PogodaevMikhailEmailService emailService;

    @Transactional
    public PogodaevMikhailEnrollmentResponse enroll(PogodaevMikhailEnrollmentRequest request, String username) {
        PogodaevMikhailUser student = userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username));

        PogodaevMikhailCourse course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + request.getCourseId()));

        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new PogodaevMikhailBadRequestException("Already enrolled in this course");
        }

        PogodaevMikhailEnrollment enrollment = PogodaevMikhailEnrollment.builder()
                .student(student)
                .course(course)
                .build();

        PogodaevMikhailEnrollment saved = enrollmentRepository.save(enrollment);
        emailService.sendEnrollmentConfirmation(student.getEmail(), student.getUsername(), course.getTitle());

        log.info("User '{}' enrolled in course '{}'", username, course.getTitle());
        return toResponse(saved);
    }

    public List<PogodaevMikhailEnrollmentResponse> getByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<PogodaevMikhailEnrollmentResponse> getByCurrentUser(String username) {
        PogodaevMikhailUser student = userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username));
        return getByStudent(student.getId());
    }

    public List<PogodaevMikhailEnrollmentResponse> getByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PogodaevMikhailEnrollmentResponse toResponse(PogodaevMikhailEnrollment e) {
        return PogodaevMikhailEnrollmentResponse.builder()
                .id(e.getId())
                .studentId(e.getStudent().getId())
                .studentUsername(e.getStudent().getUsername())
                .courseId(e.getCourse().getId())
                .courseTitle(e.getCourse().getTitle())
                .status(e.getStatus().name())
                .progressPercent(e.getProgressPercent())
                .enrolledAt(e.getEnrolledAt())
                .completedAt(e.getCompletedAt())
                .build();
    }
}
