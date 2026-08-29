package ExamHub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ExamHub.dto.ExamRequest;
import ExamHub.entity.Category;
import ExamHub.entity.Exam;
import ExamHub.repository.CategoryRepository;
import ExamHub.repository.ExamRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final CategoryRepository categoryRepository;

    public Exam createExam(ExamRequest request) {

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        if (request.getPassingMarks() > request.getTotalMarks()) {
            throw new IllegalArgumentException(
                    "Passing marks cannot be greater than total marks"
            );
        }

        Exam exam = Exam.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .instructions(request.getInstructions())
                .durationMinutes(request.getDurationMinutes())
                .totalMarks(request.getTotalMarks())
                .passingMarks(request.getPassingMarks())
                .difficulty(request.getDifficulty())
                .category(category)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(Exam.ExamStatus.DRAFT)
                .published(false)
                .build();

        return examRepository.save(exam);
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public List<Exam> getPublishedExams() {
        return examRepository.findByPublishedTrue();
    }

    public Exam getById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Exam not found"));
    }

    public List<Exam> getByCategory(Long categoryId) {
        return examRepository.findByCategoryId(categoryId);
    }

    public List<Exam> getByDifficulty(Exam.Difficulty difficulty) {
        return examRepository.findByDifficulty(difficulty);
    }

    public Exam publishExam(Long id) {

        Exam exam = getById(id);

        exam.setPublished(true);
        exam.setStatus(Exam.ExamStatus.PUBLISHED);

        return examRepository.save(exam);
    }

    public Exam closeExam(Long id) {

        Exam exam = getById(id);

        exam.setPublished(false);
        exam.setStatus(Exam.ExamStatus.CLOSED);

        return examRepository.save(exam);
    }

    public void deleteExam(Long id) {
        Exam exam = getById(id);
        examRepository.delete(exam);
    }
}