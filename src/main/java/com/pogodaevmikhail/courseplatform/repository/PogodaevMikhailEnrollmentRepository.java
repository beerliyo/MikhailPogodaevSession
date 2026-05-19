package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PogodaevMikhailEnrollmentRepository extends JpaRepository<PogodaevMikhailEnrollment, Long> {

    List<PogodaevMikhailEnrollment> findByStudentId(Long studentId);

    List<PogodaevMikhailEnrollment> findByCourseId(Long courseId);

    Optional<PogodaevMikhailEnrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
