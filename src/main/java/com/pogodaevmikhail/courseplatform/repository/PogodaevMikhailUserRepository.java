package com.pogodaevmikhail.courseplatform.repository;

import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PogodaevMikhailUserRepository extends JpaRepository<PogodaevMikhailUser, Long> {

    Optional<PogodaevMikhailUser> findByUsername(String username);

    Optional<PogodaevMikhailUser> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
