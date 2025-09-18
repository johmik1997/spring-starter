package com.edis.edis.Dto.Response.Question;

import com.edis.edis.Dto.Response.Answer.AnswerResponse;
import com.edis.edis.Entity.Answer.AnswerEntity;
import com.edis.edis.Enums.Question.PatientType;
import com.edis.edis.Enums.Question.QuestionStatus;
import com.edis.edis.Enums.User.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QuestionResponse {

    private String questionUuid;
    private String description;
    private QuestionStatus questionStatus;

    private int patientAge;
    private PatientType patientType;
    private Gender patientGender;
    private float weight;

    private String diagnosis;
    private String currentMedication;
    private String concurrentMedication;
    private String allergies;
    private String otherInformation;
    private String responseUrgency;

    private String userUuid;
    private String createdAt;
    private String updatedAt;
    private String firstName;
    // ✅ Add this field
    private AnswerResponse answer;

    public QuestionResponse(@Size(min = 36, max = 40) String questionUuid, @Size(min = 10,max = 200) String description, AnswerEntity answer, @NotBlank @Size(min = 2, max = 25) String firstName, String allergies, String currentMedication, String responseUrgency, int patientAge, String diagnosis, int patientAge1, Gender patientGender, String otherInformation, float weight) {
    }
}
