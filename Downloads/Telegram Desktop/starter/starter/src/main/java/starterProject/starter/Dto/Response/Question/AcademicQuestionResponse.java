package starterProject.starter.Dto.Response.Question;

import lombok.Data;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;
import starterProject.starter.Enums.Question.QuestionStatus;

@Data
public class AcademicQuestionResponse {

    private String createdAt;
    private String updatedAt;
    private String firstName;
    private AnswerResponse answer;
    private String description;
    private QuestionStatus questionStatus;
    private String responseUrgency;
}
