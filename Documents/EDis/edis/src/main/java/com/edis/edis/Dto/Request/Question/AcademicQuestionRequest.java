package com.edis.edis.Dto.Request.Question;


import com.edis.edis.Enums.Question.QuestionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AcademicQuestionRequest {
    @NotBlank
    @Size(min = 10,max = 200)
    private String description;

    private QuestionStatus questionStatus;
    @NotBlank
    private String responseUrgency;

}
