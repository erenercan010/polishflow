package com.polishflow.repository;

import com.polishflow.entity.DailyActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {

    Optional<DailyActivity> findByUserIdAndActivityDate(Long userId, LocalDate activityDate);

    List<DailyActivity> findByUserIdAndActivityDateBetweenOrderByActivityDateAsc(
            Long userId, LocalDate from, LocalDate to);

    /** Days since {@code from} on which the user actually studied something. */
    @Query("""
            select a.activityDate from DailyActivity a
            where a.user.id = :userId and a.activityDate >= :from
              and (a.lessonsCompleted > 0 or a.wordsReviewed > 0 or a.quizzesCompleted > 0)
            """)
    List<LocalDate> findActiveDays(@Param("userId") Long userId, @Param("from") LocalDate from);
}
