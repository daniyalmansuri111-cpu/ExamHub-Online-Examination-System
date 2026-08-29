package ExamHub.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ExamHub.entity.Answer;
import ExamHub.entity.Exam;
import ExamHub.entity.ExamAttempt;
import ExamHub.entity.Option;
import ExamHub.entity.Question;
import ExamHub.entity.Result;
import ExamHub.entity.User;
import ExamHub.repository.AnswerRepository;
import ExamHub.repository.ExamAttemptRepository;
import ExamHub.repository.OptionRepository;
import ExamHub.repository.QuestionRepository;
import ExamHub.repository.ResultRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExamSubmissionService {

    private final ExamAttemptRepository examAttemptRepository;

    private final AnswerRepository answerRepository;

    private final OptionRepository optionRepository;

    private final QuestionRepository questionRepository;

    private final ResultRepository resultRepository;


    // =========================================================
    // START EXAM
    // =========================================================

    @Transactional
    public ExamAttempt startExam(
            User student,
            Exam exam) {

        return examAttemptRepository
                .findByStudentIdAndExamIdAndStatus(
                        student.getId(),
                        exam.getId(),
                        ExamAttempt.AttemptStatus.IN_PROGRESS
                )
                .orElseGet(() -> {

                    ExamAttempt attempt =
                            ExamAttempt.builder()
                                    .student(student)
                                    .exam(exam)
                                    .startedAt(
                                            LocalDateTime.now()
                                    )
                                    .status(
                                            ExamAttempt.AttemptStatus.IN_PROGRESS
                                    )
                                    .correctAnswers(0)
                                    .wrongAnswers(0)
                                    .unanswered(0)
                                    .score(0)
                                    .percentage(0.0)
                                    .build();

                    return examAttemptRepository.save(attempt);
                });
    }


    // =========================================================
    // SUBMIT EXAM
    // =========================================================

    @Transactional
    public Result submitExam(
            User student,
            Exam exam,
            Map<Long, Long> selectedAnswers) {

        // -----------------------------------------------------
        // FIND ACTIVE ATTEMPT
        // -----------------------------------------------------

        ExamAttempt attempt =
                examAttemptRepository
                        .findByStudentIdAndExamIdAndStatus(
                                student.getId(),
                                exam.getId(),
                                ExamAttempt.AttemptStatus.IN_PROGRESS
                        )
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "No active exam attempt found."
                                )
                        );


        // -----------------------------------------------------
        // GET ALL QUESTIONS
        // -----------------------------------------------------

        List<Question> questions =
                questionRepository
                        .findByExamIdOrderByQuestionOrderAsc(
                                exam.getId()
                        );


        // -----------------------------------------------------
        // DELETE OLD ANSWERS FOR THIS ATTEMPT
        // -----------------------------------------------------

        List<Answer> oldAnswers =
                answerRepository.findByAttemptId(
                        attempt.getId()
                );

        if (!oldAnswers.isEmpty()) {

            answerRepository.deleteAll(oldAnswers);

            answerRepository.flush();
        }


        // -----------------------------------------------------
        // COUNTERS
        // -----------------------------------------------------

        int correctAnswers = 0;

        int wrongAnswers = 0;

        int unanswered = 0;

        int score = 0;


        // =====================================================
        // PROCESS EVERY QUESTION
        // =====================================================

        for (Question question : questions) {

            Long selectedOptionId =
                    selectedAnswers.get(
                            question.getId()
                    );


            // =================================================
            // UNANSWERED QUESTION
            // =================================================

            if (selectedOptionId == null) {

                Answer answer =
                        Answer.builder()
                                .attempt(attempt)
                                .question(question)
                                .selectedOption(null)
                                .correct(false)
                                .marksAwarded(0)
                                .answeredAt(null)
                                .build();

                answerRepository.save(answer);

                unanswered++;

                continue;
            }


            // =================================================
            // GET SELECTED OPTION
            // =================================================

            Option selectedOption =
                    optionRepository
                            .findById(selectedOptionId)
                            .orElse(null);


            // =================================================
            // INVALID OPTION
            // =================================================

            if (selectedOption == null
                    || selectedOption.getQuestion() == null
                    || selectedOption.getQuestion().getId() == null
                    || !selectedOption
                            .getQuestion()
                            .getId()
                            .equals(question.getId())) {

                Answer answer =
                        Answer.builder()
                                .attempt(attempt)
                                .question(question)
                                .selectedOption(null)
                                .correct(false)
                                .marksAwarded(0)
                                .answeredAt(
                                        LocalDateTime.now()
                                )
                                .build();

                answerRepository.save(answer);

                wrongAnswers++;

                continue;
            }


            // =================================================
            // CHECK CORRECTNESS
            // =================================================

            boolean correct =
                    selectedOption.isCorrect();


            int marksAwarded =
                    correct
                            ? question.getMarks()
                            : 0;


            // =================================================
            // CREATE ANSWER RECORD
            // =================================================

            Answer answer =
                    Answer.builder()
                            .attempt(attempt)
                            .question(question)
                            .selectedOption(selectedOption)
                            .correct(correct)
                            .marksAwarded(marksAwarded)
                            .answeredAt(
                                    LocalDateTime.now()
                            )
                            .build();


            answerRepository.save(answer);


            // =================================================
            // UPDATE SCORE
            // =================================================

            if (correct) {

                correctAnswers++;

                score += marksAwarded;

            } else {

                wrongAnswers++;
            }
        }


        // -----------------------------------------------------
        // FORCE ALL ANSWERS INTO DATABASE
        // -----------------------------------------------------

        answerRepository.flush();


        // -----------------------------------------------------
        // SAFETY CALCULATION
        // -----------------------------------------------------

        unanswered =
                questions.size()
                        - correctAnswers
                        - wrongAnswers;


        if (unanswered < 0) {

            unanswered = 0;
        }


        // -----------------------------------------------------
        // CALCULATE PERCENTAGE
        // -----------------------------------------------------

        int totalMarks =
                exam.getTotalMarks();


        double percentage =
                totalMarks > 0
                        ? ((double) score / totalMarks) * 100.0
                        : 0.0;


        // -----------------------------------------------------
        // PASS / FAIL
        // -----------------------------------------------------

        boolean passed =
                score >= exam.getPassingMarks();


        // -----------------------------------------------------
        // UPDATE ATTEMPT
        // -----------------------------------------------------

        attempt.setScore(score);

        attempt.setPercentage(percentage);

        attempt.setCorrectAnswers(
                correctAnswers
        );

        attempt.setWrongAnswers(
                wrongAnswers
        );

        attempt.setUnanswered(
                unanswered
        );

        attempt.setSubmittedAt(
                LocalDateTime.now()
        );

        attempt.setStatus(
                ExamAttempt.AttemptStatus.SUBMITTED
        );


        examAttemptRepository.save(attempt);


        // -----------------------------------------------------
        // CREATE RESULT
        // -----------------------------------------------------

        Result result =
                Result.builder()
                        .attempt(attempt)
                        .student(student)
                        .exam(exam)
                        .score(score)
                        .totalMarks(totalMarks)
                        .percentage(percentage)
                        .correctAnswers(correctAnswers)
                        .wrongAnswers(wrongAnswers)
                        .unanswered(unanswered)
                        .passed(passed)
                        .completedAt(
                                LocalDateTime.now()
                        )
                        .build();


        return resultRepository.save(result);
    }
}