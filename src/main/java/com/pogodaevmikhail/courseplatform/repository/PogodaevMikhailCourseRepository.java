package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailCourse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PogodaevMikhailCourseRepository extends JpaRepository<PogodaevMikhailCourse, Long> {

    List<PogodaevMikhailCourse> findByInstructorId(Long instructorId);

    List<PogodaevMikhailCourse> findByIsPublishedTrue();

    @Query("SELECT c FROM PogodaevMikhailCourse c WHERE c.isPublished = true " +
            "AND (:search IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:category IS NULL OR c.category = :category) " +
            "AND (:level IS NULL OR c.level = :level)")
    Page<PogodaevMikhailCourse> findAllWithFilters(
            @Param("search") String search,
            @Param("category") PogodaevMikhailCourse.Category category,
            @Param("level") PogodaevMikhailCourse.Level level,
            Pageable pageable
    );
}
