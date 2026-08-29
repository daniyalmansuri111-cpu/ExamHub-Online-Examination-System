package ExamHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ExamHub.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByExamIdOrderByQuestionOrderAsc(Long examId);

    long countByExamId(Long examId);

    void deleteByExamId(Long examId);
}