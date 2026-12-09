package com.polishflow.repository;

import com.polishflow.dto.StatusCount;
import com.polishflow.entity.ReviewProgress;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReviewProgressRepository extends JpaRepository<ReviewProgress, Long> {

    boolean existsByUserIdAndCatalogItemId(Long userId, Long catalogItemId);

    /** Items whose review date has come: today or earlier. */
    long countByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date);

    /**
     * The cards due for review, most overdue first, with the item, its lesson
     * and topic loaded in the same query.
     */
    @Query("""
            select rp from ReviewProgress rp
            join fetch rp.catalogItem i
            join fetch i.lesson l
            join fetch l.topic
            where rp.user.id = :userId and rp.nextReviewDate <= :date
            order by rp.nextReviewDate, rp.id
            """)
    List<ReviewProgress> findDue(@Param("userId") Long userId, @Param("date") LocalDate date, Pageable pageable);

    /** How many of the user's items are in each learning status. */
    @Query("""
            select new com.polishflow.dto.StatusCount(rp.status, count(rp))
            from ReviewProgress rp where rp.user.id = :userId group by rp.status
            """)
    List<StatusCount> countByStatus(@Param("userId") Long userId);

    /** Every item the user has met, with its lesson and topic loaded. */
    @Query("""
            select rp from ReviewProgress rp
            join fetch rp.catalogItem i
            join fetch i.lesson l
            join fetch l.topic
            where rp.user.id = :userId
            """)
    List<ReviewProgress> findAllWithItems(@Param("userId") Long userId);

    /**
     * One card, locked until the transaction ends. If the same answer is sent
     * twice at once, the second request waits and then sees the card is no
     * longer due.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select rp from ReviewProgress rp where rp.user.id = :userId and rp.catalogItem.id = :itemId")
    Optional<ReviewProgress> findForUpdate(@Param("userId") Long userId, @Param("itemId") Long catalogItemId);
}
