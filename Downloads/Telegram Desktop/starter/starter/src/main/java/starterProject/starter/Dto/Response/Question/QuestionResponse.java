package starterProject.starter.Dto.Response.Question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;
import starterProject.starter.Entity.Answer.AnswerEntity;
import starterProject.starter.Enums.Question.PatientType;
import starterProject.starter.Enums.Question.QuestionStatus;
import starterProject.starter.Enums.User.Gender;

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
