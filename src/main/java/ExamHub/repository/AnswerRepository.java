package ExamHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ExamHub.entity.Answer;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {

    List<Answer> findByQuestionId(Long questionId);

    List<Answer> findByAttemptId(Long attemptId);

    @Query("""
        SELECT a
        FROM Answer a
        JOIN FETCH a.question q
        WHERE a.attempt.id = :attemptId
        ORDER BY q.questionOrder ASC
    """)
    List<Answer> findAnswersForAttempt(
            @Param("attemptId") Long attemptId
    );
}