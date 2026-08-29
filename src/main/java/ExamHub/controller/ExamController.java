package ExamHub.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ExamHub.entity.Exam;
import ExamHub.entity.ExamAttempt;
import ExamHub.entity.Option;
import ExamHub.entity.Question;
import ExamHub.entity.Result;
import ExamHub.entity.User;
import ExamHub.repository.OptionRepository;
import ExamHub.repository.QuestionRepository;
import ExamHub.repository.UserRepository;
import ExamHub.service.ExamService;
import ExamHub.service.ExamSubmissionService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final UserRepository userRepository;
    private final ExamSubmissionService examSubmissionService;

    @GetMapping("/student/exam/{id}")
    public String examInstructions(
            @PathVariable Long id,
            Model model) {

        Exam exam = examService.getById(id);

        model.addAttribute("exam", exam);

        return "student/exam-instructions";
    }

    @GetMapping("/student/exam/{id}/start")
    public String startExam(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        /*
         * Get logged-in student.
         */
        User student =
                userRepository
                        .findByEmail(principal.getName())
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "Logged-in user not found."
                                )
                        );

        /*
         * Make sure this is a student account.
         */
        if (student.getRole() != User.Role.STUDENT) {
            throw new IllegalStateException(
                    "Only students can start exams."
            );
        }

        /*
         * Get exam.
         */
        Exam exam =
                examService.getById(id);

        /*
         * Check whether the student already has
         * an exam in progress.
         */
        ExamAttempt attempt =
                examSubmissionService.startExam(
                        student,
                        exam
                );

        /*
         * Load questions.
         */
        List<Question> questions =
                questionRepository
                        .findByExamIdOrderByQuestionOrderAsc(
                                id
                        );

        /*
         * Load options for every question.
         */
        Map<Long, List<Option>> questionOptions =
                new HashMap<>();

        for (Question question : questions) {

            List<Option> options =
                    optionRepository
                            .findByQuestionIdOrderByOptionOrderAsc(
                                    question.getId()
                            );

            questionOptions.put(
                    question.getId(),
                    options
            );
        }

        model.addAttribute(
                "exam",
                exam
        );

        model.addAttribute(
                "questions",
                questions
        );

        model.addAttribute(
                "questionOptions",
                questionOptions
        );

        model.addAttribute(
                "attempt",
                attempt
        );

        return "student/exam";
    }

    @PostMapping("/student/exam/{id}/submit")
    public String submitExam(
            @PathVariable Long id,
            @RequestParam Map<String, String> formData,
            Principal principal) {

        /*
         * Get logged-in student.
         */
        User student =
                userRepository
                        .findByEmail(principal.getName())
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "Logged-in user not found."
                                )
                        );

        /*
         * Make sure this is a student.
         */
        if (student.getRole() != User.Role.STUDENT) {
            throw new IllegalStateException(
                    "Only students can submit exams."
            );
        }

        /*
         * Get exam.
         */
        Exam exam =
                examService.getById(id);

        /*
         * Convert submitted answers.
         *
         * question-1 = option ID
         * question-2 = option ID
         */
        Map<Long, Long> selectedAnswers =
                new HashMap<>();

        for (Map.Entry<String, String> entry
                : formData.entrySet()) {

            String key =
                    entry.getKey();

            if (key.startsWith("question-")) {

                try {

                    Long questionId =
                            Long.parseLong(
                                    key.substring(
                                            "question-".length()
                                    )
                            );

                    Long optionId =
                            Long.parseLong(
                                    entry.getValue()
                            );

                    selectedAnswers.put(
                            questionId,
                            optionId
                    );

                } catch (NumberFormatException ignored) {

                    /*
                     * Ignore invalid values.
                     */
                }
            }
        }

        /*
         * Submit and calculate result.
         */
        Result result =
                examSubmissionService.submitExam(
                        student,
                        exam,
                        selectedAnswers
                );

        /*
         * Open result page.
         */
        return "redirect:/student/result/"
                + result.getId();
    }
}