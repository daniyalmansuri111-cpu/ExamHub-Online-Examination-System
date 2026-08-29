package ExamHub.dto;

import ExamHub.entity.Question;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestionRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    private String explanation;

    @NotNull(message = "Marks are required")
    @Min(value = 1, message = "Marks must be at least 1")
    private Integer marks;

    @NotNull(message = "Question order is required")
    @Min(value = 1, message = "Question order must start from 1")
    private Integer questionOrder;

    @NotNull(message = "Difficulty is required")
    private Question.Difficulty difficulty;

    @NotNull(message = "Question type is required")
    private Question.QuestionType type;

    @NotNull(message = "Exam is required")
    private Long examId;

    private List<OptionRequest> options;
}