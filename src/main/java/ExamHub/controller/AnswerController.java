package ExamHub.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import ExamHub.entity.Answer;
import ExamHub.entity.Result;
import ExamHub.entity.User;
import ExamHub.repository.AnswerRepository;
import ExamHub.repository.ResultRepository;
import ExamHub.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerRepository answerRepository;
    private final ResultRepository resultRepository;
    private final UserRepository userRepository;

    @GetMapping("/student/result/{resultId}/answers")
    public String reviewAnswers(
            @PathVariable Long resultId,
            Principal principal,
            Model model) {

        // Get logged-in student
        User student = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Logged-in student not found."
                        )
                );

        // Student only
        if (student.getRole() != User.Role.STUDENT) {
            throw new IllegalStateException(
                    "Student account required."
            );
        }

        // Get result
        Result result = resultRepository
                .findById(resultId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Result not found: " + resultId
                        )
                );

        // Security check
        if (result.getStudent() == null
                || !result.getStudent()
                        .getId()
                        .equals(student.getId())) {

            throw new IllegalStateException(
                    "You are not allowed to view these answers."
            );
        }

        // Get attempt
        if (result.getAttempt() == null
                || result.getAttempt().getId() == null) {

            throw new IllegalStateException(
                    "Exam attempt not found."
            );
        }

        Long attemptId =
                result.getAttempt().getId();

        // Get ALL answers belonging to this attempt
        List<Answer> answers =
                answerRepository.findByAttemptId(attemptId);

        // Sort answers according to question order
        answers.sort((a, b) -> {

            if (a.getQuestion() == null
                    || b.getQuestion() == null) {
                return 0;
            }

            Integer orderA =
                    a.getQuestion().getQuestionOrder();

            Integer orderB =
                    b.getQuestion().getQuestionOrder();

            if (orderA == null && orderB == null) {
                return 0;
            }

            if (orderA == null) {
                return 1;
            }

            if (orderB == null) {
                return -1;
            }

            return orderA.compareTo(orderB);
        });

        // Add data to page
        model.addAttribute(
                "student",
                student
        );

        model.addAttribute(
                "result",
                result
        );

        model.addAttribute(
                "answers",
                answers
        );

        return "student/answers";
    }
}