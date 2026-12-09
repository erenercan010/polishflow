package com.polishflow.repository;

import com.polishflow.entity.ReviewProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewProgressRepository extends JpaRepository<ReviewProgress, Long> {

    Optional<ReviewProgress> findByUserIdAndCatalogItemId(Long userId, Long catalogItemId);
}
