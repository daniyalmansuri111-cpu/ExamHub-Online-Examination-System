package ExamHub.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import ExamHub.entity.Exam;
import ExamHub.entity.ExamAttempt;
import ExamHub.entity.User;
import ExamHub.repository.ExamAttemptRepository;
import ExamHub.repository.ExamRepository;
import ExamHub.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExamAttemptService {

    private final ExamAttemptRepository attemptRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;

    public ExamAttempt startExam(Long studentId, Long examId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Exam not found"));

        if (!exam.isPublished()) {
            throw new IllegalArgumentException("Exam is not available");
        }

        ExamAttempt attempt = ExamAttempt.builder()
                .student(student)
                .exam(exam)
                .startedAt(LocalDateTime.now())
                .status(ExamAttempt.AttemptStatus.IN_PROGRESS)
                .correctAnswers(0)
                .wrongAnswers(0)
                .unanswered(0)
                .build();

        return attemptRepository.save(attempt);
    }

    public ExamAttempt getById(Long id) {
        return attemptRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Exam attempt not found"));
    }

    public List<ExamAttempt> getStudentAttempts(Long studentId) {
        return attemptRepository
                .findByStudentIdOrderByStartedAtDesc(studentId);
    }

    public List<ExamAttempt> getExamAttempts(Long examId) {
        return attemptRepository
                .findByExamIdOrderByStartedAtDesc(examId);
    }
}