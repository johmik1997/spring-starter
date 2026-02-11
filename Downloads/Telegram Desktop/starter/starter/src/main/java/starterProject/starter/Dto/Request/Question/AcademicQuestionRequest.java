package starterProject.starter.Dto.Request.Question;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import starterProject.starter.Enums.Question.QuestionStatus;

@Data
public class AcademicQuestionRequest {
    @NotBlank
    @Size(min = 10,max = 200)
    private String description;

    private QuestionStatus questionStatus;
    @NotBlank
    private String responseUrgency;

}
