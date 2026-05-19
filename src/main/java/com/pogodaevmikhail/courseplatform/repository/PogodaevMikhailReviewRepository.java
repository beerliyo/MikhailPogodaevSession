package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PogodaevMikhailReviewRepository extends JpaRepository<PogodaevMikhailReview, Long> {

    List<PogodaevMikhailReview> findByCourseId(Long courseId);

    Optional<PogodaevMikhailReview> findByAuthorIdAndCourseId(Long authorId, Long courseId);

    @Query("SELECT AVG(r.rating) FROM PogodaevMikhailReview r WHERE r.course.id = :courseId")
    Double findAverageRatingByCourseId(@Param("courseId") Long courseId);
}
