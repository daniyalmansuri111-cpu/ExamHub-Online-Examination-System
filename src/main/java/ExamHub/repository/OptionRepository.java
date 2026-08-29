package ExamHub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ExamHub.entity.Option;

public interface OptionRepository extends JpaRepository<Option, Long> {

    List<Option> findByQuestionIdOrderByOptionOrderAsc(
            Long questionId
    );

    void deleteByQuestionId(Long questionId);
}