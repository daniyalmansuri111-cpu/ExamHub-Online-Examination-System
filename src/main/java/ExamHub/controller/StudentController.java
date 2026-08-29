package ExamHub.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ExamHub.entity.Exam;
import ExamHub.service.ExamService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class StudentController {

    private final ExamService examService;

    @GetMapping("/student/dashboard")
    public String dashboard(Model model) {

        List<Exam> availableExams =
                examService.getPublishedExams();

        model.addAttribute(
                "availableExams",
                availableExams
        );

        return "student/dashboard";
    }
}