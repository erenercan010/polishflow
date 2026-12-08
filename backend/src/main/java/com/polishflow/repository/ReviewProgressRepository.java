package com.polishflow.repository;

import com.polishflow.entity.ReviewProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewProgressRepository extends JpaRepository<ReviewProgress, Long> {

    /** "VocabularyUserId" walks the relation: progress -> vocabulary -> user -> id. */
    Optional<ReviewProgress> findByVocabularyIdAndVocabularyUserId(Long vocabularyId, Long userId);
}
