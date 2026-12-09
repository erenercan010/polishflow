package com.polishflow.repository;

import com.polishflow.entity.Difficulty;
import com.polishflow.entity.Vocabulary;
import com.polishflow.entity.WordCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {

    /**
     * One page of a user's words, optionally filtered.
     * <p>
     * "(:category is null or ...)" switches a filter off when no value is given.
     * The search pattern is always present: the service passes "%" to match
     * everything. Sorting and paging are added by Spring from the Pageable.
     */
    @Query("""
            select v from Vocabulary v
            where v.user.id = :userId
              and (:category is null or v.category = :category)
              and (:difficulty is null or v.difficulty = :difficulty)
              and (lower(v.polishWord) like :pattern escape '\\'
                   or lower(v.turkishTranslation) like :pattern escape '\\'
                   or lower(coalesce(v.englishTranslation, '')) like :pattern escape '\\')
            """)
    Page<Vocabulary> search(@Param("userId") Long userId,
                            @Param("category") WordCategory category,
                            @Param("difficulty") Difficulty difficulty,
                            @Param("pattern") String pattern,
                            Pageable pageable);

    /**
     * Always look a word up together with its owner. Using plain findById(id)
     * would let one user read another user's word by guessing its id.
     */
    Optional<Vocabulary> findByIdAndUserId(Long id, Long userId);

    /** Used when creating: does this user already have this word with this translation? */
    boolean existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCase(
            Long userId, String polishWord, String turkishTranslation);

    /** Used when editing: same question, but ignoring the word being edited. */
    boolean existsByUserIdAndPolishWordIgnoreCaseAndTurkishTranslationIgnoreCaseAndIdNot(
            Long userId, String polishWord, String turkishTranslation, Long id);

    long countByUserId(Long userId);
}
