package ExamHub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ExamHub.entity.Result;
import ExamHub.repository.ResultRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final ResultRepository resultRepository;

    public Result getById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Result not found"));
    }

    public Result getByAttempt(Long attemptId) {
        return resultRepository.findByAttemptId(attemptId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Result not found"));
    }

    public List<Result> getStudentResults(Long studentId) {
        return resultRepository
                .findByStudentIdOrderByCompletedAtDesc(studentId);
    }

    public List<Result> getExamResults(Long examId) {
        return resultRepository
                .findByExamIdOrderByPercentageDesc(examId);
    }

    public long countStudentResults(Long studentId) {
        return resultRepository.countByStudentId(studentId);
    }

    public long countPassedResults(Long studentId) {
        return resultRepository.countByStudentIdAndPassedTrue(studentId);
    }

    public long countExamResults(Long examId) {
        return resultRepository.countByExamId(examId);
    }

    public Result save(Result result) {
        return resultRepository.save(result);
    }
}