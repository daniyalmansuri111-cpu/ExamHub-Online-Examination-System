package ExamHub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ExamHub.entity.Result;

public interface ResultRepository extends JpaRepository<Result, Long> {

    List<Result> findByStudentIdOrderByCompletedAtDesc(Long studentId);

    List<Result> findByExamIdOrderByPercentageDesc(Long examId);

    Optional<Result> findByAttemptId(Long attemptId);

    long countByStudentId(Long studentId);

    long countByStudentIdAndPassedTrue(Long studentId);

    long countByExamId(Long examId);
}