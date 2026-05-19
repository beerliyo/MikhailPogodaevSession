package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailLesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PogodaevMikhailLessonRepository extends JpaRepository<PogodaevMikhailLesson, Long> {

    List<PogodaevMikhailLesson> findByCourseIdOrderByOrderIndexAsc(Long courseId);
}
