package ExamHub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OptionRequest {

    @NotBlank(message = "Option text is required")
    private String optionText;

    @NotNull(message = "Correct status is required")
    private Boolean correct;

    @NotNull(message = "Option order is required")
    private Integer optionOrder;
}