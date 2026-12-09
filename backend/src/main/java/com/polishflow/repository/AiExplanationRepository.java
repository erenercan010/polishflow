package com.polishflow.repository;

import com.polishflow.entity.AiExplanation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface AiExplanationRepository extends JpaRepository<AiExplanation, Long> {

    Optional<AiExplanation> findByCatalogItemId(Long catalogItemId);

    /** How many explanations this user has caused to be generated since the given moment. */
    long countByRequestedByIdAndCreatedAtGreaterThanEqual(Long userId, Instant since);
}
