package ExamHub.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ExamHub.dto.OptionRequest;
import ExamHub.dto.QuestionRequest;
import ExamHub.entity.Exam;
import ExamHub.entity.Option;
import ExamHub.entity.Question;
import ExamHub.repository.ExamRepository;
import ExamHub.repository.OptionRepository;
import ExamHub.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final ExamRepository examRepository;

    @Transactional
    public Question createQuestion(QuestionRequest request) {

        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Exam not found"));

        Question question = Question.builder()
                .questionText(request.getQuestionText())
                .explanation(request.getExplanation())
                .marks(request.getMarks())
                .questionOrder(request.getQuestionOrder())
                .difficulty(request.getDifficulty())
                .type(request.getType())
                .exam(exam)
                .build();

        Question savedQuestion = questionRepository.save(question);

        if (request.getOptions() != null) {
            for (OptionRequest optionRequest : request.getOptions()) {

                Option option = Option.builder()
                        .optionText(optionRequest.getOptionText())
                        .correct(Boolean.TRUE.equals(optionRequest.getCorrect()))
                        .optionOrder(optionRequest.getOptionOrder())
                        .question(savedQuestion)
                        .build();

                optionRepository.save(option);
            }
        }

        return savedQuestion;
    }

    public List<Question> getQuestionsByExam(Long examId) {
        return questionRepository.findByExamIdOrderByQuestionOrderAsc(examId);
    }

    public Question getById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));
    }

    public List<Option> getOptions(Long questionId) {
        return optionRepository.findByQuestionIdOrderByOptionOrderAsc(questionId);
    }

    @Transactional
    public void deleteQuestion(Long id) {

        Question question = getById(id);

        optionRepository.deleteByQuestionId(id);
        questionRepository.delete(question);
    }

    public long countQuestions(Long examId) {
        return questionRepository.countByExamId(examId);
    }
}