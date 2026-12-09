package com.polishflow.repository;

import com.polishflow.entity.ReviewProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ReviewProgressRepository extends JpaRepository<ReviewProgress, Long> {

    Optional<ReviewProgress> findByUserIdAndCatalogItemId(Long userId, Long catalogItemId);

    boolean existsByUserIdAndCatalogItemId(Long userId, Long catalogItemId);

    /** Items whose review date has come: today or earlier. */
    long countByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date);
}
