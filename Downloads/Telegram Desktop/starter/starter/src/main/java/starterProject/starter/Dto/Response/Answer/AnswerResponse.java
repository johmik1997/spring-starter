package starterProject.starter.Dto.Response.Answer;

import lombok.Data;

@Data
public class AnswerResponse {
    private String answerDescription;
    private String answerDetailFileUrl; // Changed to store file URL/path instead of file content
    private String userUuid;
    private String questionUuid;
    private String answerUuid;
    private String createdAt;
    private String updatedAt;
    private String answerGiverFirstName;
}