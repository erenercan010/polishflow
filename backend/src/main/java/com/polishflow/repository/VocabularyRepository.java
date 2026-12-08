package com.polishflow.repository;

import com.polishflow.entity.Vocabulary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {

    List<Vocabulary> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Always look a word up together with its owner. Using plain findById(id)
     * would let one user read another user's word by guessing its id.
     */
    Optional<Vocabulary> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCase(
            Long userId, String polishWord, String turkishTranslation);

    long countByUserId(Long userId);
}
