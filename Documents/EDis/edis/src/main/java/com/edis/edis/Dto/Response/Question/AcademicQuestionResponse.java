package com.edis.edis.Dto.Response.Question;

import com.edis.edis.Dto.Response.Answer.AnswerResponse;
import com.edis.edis.Enums.Question.QuestionStatus;
import lombok.Data;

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
