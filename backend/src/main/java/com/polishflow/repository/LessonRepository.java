package com.polishflow.repository;

import com.polishflow.dto.LevelCount;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.Lesson;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    /**
     * Lessons of a level the user has not completed yet, in study order.
     * Called with a page size of 1 it answers "which lesson comes next?".
     */
    @Query("""
            select l from Lesson l
            join fetch l.topic
            where l.cefrLevel = :level
              and not exists (select ul.id from UserLesson ul
                              where ul.user.id = :userId and ul.lesson = l and ul.completedAt is not null)
            order by l.sequenceNumber
            """)
    List<Lesson> findNotCompleted(@Param("level") CefrLevel level, @Param("userId") Long userId, Pageable pageable);

    long countByCefrLevel(CefrLevel level);

    @Query("select new com.polishflow.dto.LevelCount(l.cefrLevel, count(l)) from Lesson l group by l.cefrLevel")
    List<LevelCount> countPerLevel();
}
