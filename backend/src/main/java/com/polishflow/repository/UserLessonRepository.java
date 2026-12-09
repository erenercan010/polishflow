package com.polishflow.repository;

import com.polishflow.dto.LevelCount;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.UserLesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UserLessonRepository extends JpaRepository<UserLesson, Long> {

    /** The lesson given to the user for a day, with lesson and topic loaded. */
    @Query("""
            select ul from UserLesson ul
            join fetch ul.lesson l
            join fetch l.topic
            where ul.user.id = :userId and ul.assignedDate = :date
            """)
    Optional<UserLesson> findForDay(@Param("userId") Long userId, @Param("date") LocalDate date);

    Optional<UserLesson> findByUserIdAndLessonId(Long userId, Long lessonId);

    @Query("""
            select count(ul) from UserLesson ul
            where ul.user.id = :userId and ul.lesson.cefrLevel = :level and ul.completedAt is not null
            """)
    long countCompleted(@Param("userId") Long userId, @Param("level") CefrLevel level);

    @Query("""
            select new com.polishflow.dto.LevelCount(ul.lesson.cefrLevel, count(ul))
            from UserLesson ul
            where ul.user.id = :userId and ul.completedAt is not null
            group by ul.lesson.cefrLevel
            """)
    List<LevelCount> countCompletedPerLevel(@Param("userId") Long userId);
}
