package ExamHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ExamHub.entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByPublishedTrue();

    List<Exam> findByCategoryId(Long categoryId);

    List<Exam> findByDifficulty(Exam.Difficulty difficulty);

    List<Exam> findByStatus(Exam.ExamStatus status);

}