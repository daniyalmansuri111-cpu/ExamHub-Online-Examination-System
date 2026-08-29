package ExamHub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ExamHub.entity.ExamAttempt;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    List<ExamAttempt> findByExamIdOrderByStartedAtDesc(Long examId);

    Optional<ExamAttempt> findByStudentIdAndExamIdAndStatus(
            Long studentId,
            Long examId,
            ExamAttempt.AttemptStatus status
    );

    long countByExamId(Long examId);

    long countByStudentId(Long studentId);
}