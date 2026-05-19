package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.request.PogodaevMikhailReviewRequest;
import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailReviewResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailCourse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailReview;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailBadRequestException;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailCourseRepository;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailReviewRepository;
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
public class PogodaevMikhailReviewService {

    private final PogodaevMikhailReviewRepository reviewRepository;
    private final PogodaevMikhailUserRepository userRepository;
    private final PogodaevMikhailCourseRepository courseRepository;

    @Transactional
    public PogodaevMikhailReviewResponse create(PogodaevMikhailReviewRequest request, String username) {
        PogodaevMikhailUser author = userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username));

        PogodaevMikhailCourse course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Course not found: " + request.getCourseId()));

        if (reviewRepository.findByAuthorIdAndCourseId(author.getId(), course.getId()).isPresent()) {
            throw new PogodaevMikhailBadRequestException("You already reviewed this course");
        }

        PogodaevMikhailReview review = PogodaevMikhailReview.builder()
                .rating(request.getRating())
                .comment(request.getComment())
                .author(author)
                .course(course)
                .build();

        return toResponse(reviewRepository.save(review));
    }

    public List<PogodaevMikhailReviewResponse> getByCourse(Long courseId) {
        return reviewRepository.findByCourseId(courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public void delete(Long id, String username) {
        PogodaevMikhailReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("Review not found: " + id));

        if (!review.getAuthor().getUsername().equals(username)) {
            throw new PogodaevMikhailBadRequestException("You can only delete your own reviews");
        }

        reviewRepository.delete(review);
    }

    private PogodaevMikhailReviewResponse toResponse(PogodaevMikhailReview r) {
        return PogodaevMikhailReviewResponse.builder()
                .id(r.getId())
                .rating(r.getRating())
                .comment(r.getComment())
                .authorId(r.getAuthor().getId())
                .authorUsername(r.getAuthor().getUsername())
                .courseId(r.getCourse().getId())
                .courseTitle(r.getCourse().getTitle())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
