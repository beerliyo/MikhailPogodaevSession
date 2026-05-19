package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PogodaevMikhailFileRepository extends JpaRepository<PogodaevMikhailFileEntity, Long> {

    Optional<PogodaevMikhailFileEntity> findByStoredName(String storedName);
}
