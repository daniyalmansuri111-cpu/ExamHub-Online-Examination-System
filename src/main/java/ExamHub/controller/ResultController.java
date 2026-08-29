package ExamHub.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import ExamHub.entity.Result;
import ExamHub.entity.User;
import ExamHub.repository.ResultRepository;
import ExamHub.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ResultController {

    private final ResultRepository resultRepository;
    private final UserRepository userRepository;


    // =========================================================
    // MY RESULTS
    // =========================================================

    @GetMapping("/student/results")
    public String myResults(
            Principal principal,
            Model model) {

        User student =
                getStudent(principal);


        List<Result> results =
                resultRepository
                        .findByStudentIdOrderByCompletedAtDesc(
                                student.getId()
                        );


        // ---------------------------------------------
        // Calculate statistics safely in Java
        // ---------------------------------------------

        double averagePercentage = 0.0;

        double highestPercentage = 0.0;


        if (!results.isEmpty()) {

            double total = 0.0;

            for (Result result : results) {

                if (result.getPercentage() != null) {

                    total += result.getPercentage();

                    if (result.getPercentage()
                            > highestPercentage) {

                        highestPercentage =
                                result.getPercentage();
                    }
                }
            }

            averagePercentage =
                    total / results.size();
        }


        // ---------------------------------------------
        // Add model data
        // ---------------------------------------------

        model.addAttribute(
                "student",
                student
        );

        model.addAttribute(
                "results",
                results
        );

        model.addAttribute(
                "averagePercentage",
                String.format(
                        "%.1f",
                        averagePercentage
                )
        );

        model.addAttribute(
                "highestPercentage",
                String.format(
                        "%.1f",
                        highestPercentage
                )
        );


        return "student/results";
    }


    // =========================================================
    // SINGLE RESULT
    // =========================================================

    @GetMapping("/student/result/{id}")
    public String showResult(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        User student =
                getStudent(principal);


        Result result =
                resultRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Result not found: " + id
                                )
                        );


        // ---------------------------------------------
        // Security check
        // ---------------------------------------------

        if (result.getStudent() == null
                || result.getStudent().getId() == null
                || !result.getStudent()
                        .getId()
                        .equals(student.getId())) {

            throw new IllegalStateException(
                    "You are not allowed to view this result."
            );
        }


        model.addAttribute(
                "student",
                student
        );

        model.addAttribute(
                "result",
                result
        );


        return "student/result";
    }


    // =========================================================
    // GET STUDENT
    // =========================================================

    private User getStudent(
            Principal principal) {

        if (principal == null) {

            throw new IllegalStateException(
                    "User is not logged in."
            );
        }


        User student =
                userRepository
                        .findByEmail(
                                principal.getName()
                        )
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "Logged-in user not found."
                                )
                        );


        if (student.getRole() != User.Role.STUDENT) {

            throw new IllegalStateException(
                    "Student account required."
            );
        }


        return student;
    }
}