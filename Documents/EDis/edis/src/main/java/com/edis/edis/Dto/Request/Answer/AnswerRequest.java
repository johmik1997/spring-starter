package com.edis.edis.Dto.Request.Answer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Setter
@Getter
public class AnswerRequest {
    @Schema(description = "Description of the answer", example = "This is a detailed answer")
    private String answerDescription;

    @Schema(description = "Detailed file for the answer", type = "string", format = "binary")
    private MultipartFile answerDetailFile;

    @Schema(description = "UUID of the user posting the answer", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userUuid;

    @Schema(description = "UUID of the question being answered", example = "123e4567-e89b-12d3-a456-426614174000")
    private String questionUuid;
}