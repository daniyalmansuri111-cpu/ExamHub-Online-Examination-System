package ExamHub.dto;

import java.time.LocalDateTime;

import ExamHub.entity.Exam;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExamRequest {

    @NotBlank(message = "Exam title is required")
    @Size(max = 150)
    private String title;

    @Size(max = 1000)
    private String description;

    @Size(max = 2000)
    private String instructions;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    @NotNull(message = "Total marks are required")
    @Min(value = 1, message = "Total marks must be at least 1")
    private Integer totalMarks;

    @NotNull(message = "Passing marks are required")
    @Min(value = 0, message = "Passing marks cannot be negative")
    private Integer passingMarks;

    @NotNull(message = "Difficulty is required")
    private Exam.Difficulty difficulty;

    @NotNull(message = "Category is required")
    private Long categoryId;

    private LocalDateTime startDate;

    private LocalDateTime endDate;
}