package ExamHub.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ExamHub.entity.Answer;
import ExamHub.entity.Category;
import ExamHub.entity.Exam;
import ExamHub.entity.Option;
import ExamHub.entity.Question;
import ExamHub.entity.Result;
import ExamHub.entity.User;
import ExamHub.repository.AnswerRepository;
import ExamHub.repository.CategoryRepository;
import ExamHub.repository.ExamAttemptRepository;
import ExamHub.repository.ExamRepository;
import ExamHub.repository.OptionRepository;
import ExamHub.repository.QuestionRepository;
import ExamHub.repository.ResultRepository;
import ExamHub.repository.UserRepository;
import ExamHub.service.ExamService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ResultRepository resultRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final AnswerRepository answerRepository;
    private final ExamService examService;


    // =========================================================
    // ADMIN DASHBOARD
    // =========================================================

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        model.addAttribute("admin", admin);
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalExams", examRepository.count());
        model.addAttribute("totalAttempts", examAttemptRepository.count());
        model.addAttribute("totalResults", resultRepository.count());

        return "admin/dashboard";
    }


    // =========================================================
    // EXAM MANAGEMENT
    // =========================================================

    @GetMapping("/admin/exams")
    public String manageExams(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        List<Exam> exams = examRepository.findAll();

        model.addAttribute("admin", admin);
        model.addAttribute("exams", exams);

        return "admin/exams";
    }


    // =========================================================
    // CREATE EXAM PAGE
    // =========================================================

    @GetMapping("/admin/exams/create")
    public String createExamPage(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        List<Category> categories =
                categoryRepository.findAll();

        model.addAttribute("admin", admin);
        model.addAttribute("categories", categories);

        return "admin/create-exam";
    }


    // =========================================================
    // CREATE EXAM
    // =========================================================

    @PostMapping("/admin/exams/create")
    public String createExam(
            Principal principal,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String instructions,
            @RequestParam Integer durationMinutes,
            @RequestParam Integer totalMarks,
            @RequestParam Integer passingMarks,
            @RequestParam Exam.Difficulty difficulty,
            @RequestParam Long categoryId,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME
            )
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME
            )
            LocalDateTime endDate) {

        getAdmin(principal);

        Category category =
                categoryRepository
                        .findById(categoryId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Category not found."
                                )
                        );

        Exam exam =
                Exam.builder()
                        .title(title)
                        .description(description)
                        .instructions(instructions)
                        .durationMinutes(durationMinutes)
                        .totalMarks(totalMarks)
                        .passingMarks(passingMarks)
                        .difficulty(difficulty)
                        .status(Exam.ExamStatus.DRAFT)
                        .published(false)
                        .startDate(startDate)
                        .endDate(endDate)
                        .category(category)
                        .build();

        examRepository.save(exam);

        return "redirect:/admin/exams";
    }


    // =========================================================
    // EDIT EXAM PAGE
    // =========================================================

    @GetMapping("/admin/exams/edit/{id}")
    public String editExamPage(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        List<Category> categories =
                categoryRepository.findAll();

        model.addAttribute("admin", admin);
        model.addAttribute("exam", exam);
        model.addAttribute("categories", categories);

        return "admin/edit-exam";
    }


    // =========================================================
    // UPDATE EXAM
    // =========================================================

    @PostMapping("/admin/exams/edit/{id}")
    public String updateExam(
            @PathVariable Long id,
            Principal principal,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String instructions,
            @RequestParam Integer durationMinutes,
            @RequestParam Integer totalMarks,
            @RequestParam Integer passingMarks,
            @RequestParam Exam.Difficulty difficulty,
            @RequestParam Long categoryId,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME
            )
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE_TIME
            )
            LocalDateTime endDate) {

        getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        Category category =
                categoryRepository
                        .findById(categoryId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Category not found."
                                )
                        );

        exam.setTitle(title);
        exam.setDescription(description);
        exam.setInstructions(instructions);
        exam.setDurationMinutes(durationMinutes);
        exam.setTotalMarks(totalMarks);
        exam.setPassingMarks(passingMarks);
        exam.setDifficulty(difficulty);
        exam.setCategory(category);
        exam.setStartDate(startDate);
        exam.setEndDate(endDate);

        examRepository.save(exam);

        return "redirect:/admin/exams";
    }


    // =========================================================
    // PUBLISH EXAM
    // =========================================================

    @GetMapping("/admin/exams/publish/{id}")
    public String publishExam(
            @PathVariable Long id,
            Principal principal) {

        getAdmin(principal);

        examService.publishExam(id);

        return "redirect:/admin/exams";
    }


    // =========================================================
    // CLOSE EXAM
    // =========================================================

    @GetMapping("/admin/exams/close/{id}")
    public String closeExam(
            @PathVariable Long id,
            Principal principal) {

        getAdmin(principal);

        examService.closeExam(id);

        return "redirect:/admin/exams";
    }


    // =========================================================
    // DELETE EXAM
    // =========================================================

    @GetMapping("/admin/exams/delete/{id}")
    public String deleteExam(
            @PathVariable Long id,
            Principal principal) {

        getAdmin(principal);

        examService.deleteExam(id);

        return "redirect:/admin/exams";
    }


    // =========================================================
    // QUESTION MANAGEMENT
    // =========================================================

    @GetMapping("/admin/questions")
    public String questions(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        List<Exam> exams =
                examRepository.findAll();

        model.addAttribute("admin", admin);
        model.addAttribute("exams", exams);

        return "admin/questions";
    }


    // =========================================================
    // QUESTIONS FOR SPECIFIC EXAM
    // =========================================================

    @GetMapping("/admin/questions/{examId}")
    public String examQuestions(
            @PathVariable Long examId,
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(examId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        List<Question> questions =
                questionRepository
                        .findByExamIdOrderByQuestionOrderAsc(
                                examId
                        );

        model.addAttribute("admin", admin);
        model.addAttribute("exam", exam);
        model.addAttribute("questions", questions);

        return "admin/questions";
    }


    // =========================================================
    // CREATE QUESTION PAGE
    // =========================================================

    @GetMapping("/admin/questions/create/{examId}")
    public String createQuestionPage(
            @PathVariable Long examId,
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(examId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        model.addAttribute("admin", admin);
        model.addAttribute("exam", exam);

        return "admin/create-question";
    }


    // =========================================================
    // CREATE QUESTION + OPTIONS
    // =========================================================

    @PostMapping("/admin/questions/create/{examId}")
    public String createQuestion(
            @PathVariable Long examId,
            Principal principal,
            @RequestParam String questionText,
            @RequestParam(required = false) String explanation,
            @RequestParam Integer marks,
            @RequestParam Integer questionOrder,
            @RequestParam Question.Difficulty difficulty,
            @RequestParam String option1,
            @RequestParam String option2,
            @RequestParam String option3,
            @RequestParam String option4,
            @RequestParam Integer correctOption) {

        getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(examId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        Question question =
                Question.builder()
                        .questionText(questionText)
                        .explanation(explanation)
                        .marks(marks)
                        .questionOrder(questionOrder)
                        .difficulty(difficulty)
                        .type(
                                Question.QuestionType
                                        .MULTIPLE_CHOICE
                        )
                        .exam(exam)
                        .build();

        questionRepository.save(question);

        Option optionOne =
                createOption(
                        option1,
                        1,
                        correctOption == 1,
                        question
                );

        Option optionTwo =
                createOption(
                        option2,
                        2,
                        correctOption == 2,
                        question
                );

        Option optionThree =
                createOption(
                        option3,
                        3,
                        correctOption == 3,
                        question
                );

        Option optionFour =
                createOption(
                        option4,
                        4,
                        correctOption == 4,
                        question
                );

        optionRepository.save(optionOne);
        optionRepository.save(optionTwo);
        optionRepository.save(optionThree);
        optionRepository.save(optionFour);

        return "redirect:/admin/questions/" + examId;
    }


    // =========================================================
    // EDIT QUESTION PAGE
    // =========================================================

    @GetMapping("/admin/questions/edit/{questionId}")
    public String editQuestionPage(
            @PathVariable Long questionId,
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        Question question =
                questionRepository
                        .findById(questionId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Question not found."
                                )
                        );

        List<Option> options =
                optionRepository
                        .findByQuestionIdOrderByOptionOrderAsc(
                                questionId
                        );

        model.addAttribute("admin", admin);
        model.addAttribute("question", question);
        model.addAttribute("options", options);

        return "admin/edit-question";
    }


    // =========================================================
    // UPDATE QUESTION + OPTIONS
    // =========================================================

    @PostMapping("/admin/questions/edit/{questionId}")
    public String updateQuestion(
            @PathVariable Long questionId,
            Principal principal,
            @RequestParam String questionText,
            @RequestParam(required = false) String explanation,
            @RequestParam Integer marks,
            @RequestParam Integer questionOrder,
            @RequestParam Question.Difficulty difficulty,
            @RequestParam String option1,
            @RequestParam String option2,
            @RequestParam String option3,
            @RequestParam String option4,
            @RequestParam Integer correctOption) {

        getAdmin(principal);

        Question question =
                questionRepository
                        .findById(questionId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Question not found."
                                )
                        );

        question.setQuestionText(questionText);
        question.setExplanation(explanation);
        question.setMarks(marks);
        question.setQuestionOrder(questionOrder);
        question.setDifficulty(difficulty);

        questionRepository.save(question);

        List<Option> options =
                optionRepository
                        .findByQuestionIdOrderByOptionOrderAsc(
                                questionId
                        );

        if (options.size() >= 4) {

            Option optionOne = options.get(0);
            Option optionTwo = options.get(1);
            Option optionThree = options.get(2);
            Option optionFour = options.get(3);

            optionOne.setOptionText(option1);
            optionOne.setCorrect(correctOption == 1);

            optionTwo.setOptionText(option2);
            optionTwo.setCorrect(correctOption == 2);

            optionThree.setOptionText(option3);
            optionThree.setCorrect(correctOption == 3);

            optionFour.setOptionText(option4);
            optionFour.setCorrect(correctOption == 4);

            optionRepository.saveAll(options);
        }

        Long examId =
                question.getExam().getId();

        return "redirect:/admin/questions/" + examId;
    }


    // =========================================================
    // CREATE OPTION
    // =========================================================

    private Option createOption(
            String text,
            int order,
            boolean correct,
            Question question) {

        return Option.builder()
                .optionText(text)
                .optionOrder(order)
                .correct(correct)
                .question(question)
                .build();
    }


    // =========================================================
    // DELETE QUESTION
    // =========================================================

    @GetMapping("/admin/questions/delete/{questionId}")
    public String deleteQuestion(
            @PathVariable Long questionId,
            Principal principal) {

        getAdmin(principal);

        Question question =
                questionRepository
                        .findById(questionId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Question not found."
                                )
                        );

        Long examId =
                question.getExam().getId();

        List<Answer> answers =
                answerRepository
                        .findByQuestionId(questionId);

        if (answers != null &&
                !answers.isEmpty()) {

            answerRepository.deleteAll(answers);
        }

        optionRepository
                .deleteByQuestionId(questionId);

        questionRepository.delete(question);

        return "redirect:/admin/questions/" + examId;
    }


    // =========================================================
    // ADMIN STUDENTS
    // =========================================================

    @GetMapping("/admin/students")
    public String students(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        List<User> students =
                userRepository
                        .findAll()
                        .stream()
                        .filter(
                                user ->
                                        user.getRole()
                                                == User.Role.STUDENT
                        )
                        .toList();

        model.addAttribute("admin", admin);
        model.addAttribute("students", students);

        return "admin/students";
    }


    // =========================================================
    // ADMIN RESULTS
    // =========================================================

    @GetMapping("/admin/results")
    public String results(
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        List<Exam> exams =
                examRepository.findAll();

        model.addAttribute("admin", admin);
        model.addAttribute("exams", exams);

        return "admin/results";
    }


    // =========================================================
    // RESULTS FOR SPECIFIC EXAM
    // =========================================================

    @GetMapping("/admin/results/exam/{examId}")
    public String examResults(
            @PathVariable Long examId,
            Principal principal,
            Model model) {

        User admin = getAdmin(principal);

        Exam exam =
                examRepository
                        .findById(examId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Exam not found."
                                )
                        );

        List<Result> results =
                resultRepository
                        .findByExamIdOrderByPercentageDesc(
                                examId
                        );

        model.addAttribute("admin", admin);
        model.addAttribute("exam", exam);
        model.addAttribute("results", results);

        return "admin/exam-results";
    }


    // =========================================================
    // GET ADMIN
    // =========================================================

    private User getAdmin(
            Principal principal) {

        User admin =
                userRepository
                        .findByEmail(principal.getName())
                        .orElseThrow(
                                () -> new IllegalStateException(
                                        "Logged-in admin not found."
                                )
                        );

        if (admin.getRole() != User.Role.ADMIN) {

            throw new IllegalStateException(
                    "Access denied. Admin account required."
            );
        }

        return admin;
    }
}