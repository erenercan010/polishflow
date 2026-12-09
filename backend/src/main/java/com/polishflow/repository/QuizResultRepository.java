package com.polishflow.repository;

import com.polishflow.dto.QuizTotals;
import com.polishflow.entity.QuizResult;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {

    List<QuizResult> findByUserIdOrderByCompletedAtDesc(Long userId);

    /** Number of quizzes and the summed answers, computed by the database. */
    @Query("""
            select new com.polishflow.dto.QuizTotals(count(q), coalesce(sum(q.correctAnswers), 0),
                                                     coalesce(sum(q.totalQuestions), 0))
            from QuizResult q where q.user.id = :userId
            """)
    QuizTotals totals(@Param("userId") Long userId);
}
