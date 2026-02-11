package starterProject.starter.Dto.Request.Question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import starterProject.starter.Enums.Question.PatientType;
import starterProject.starter.Enums.Question.QuestionStatus;
import starterProject.starter.Enums.User.Gender;

@Data
public class QuestionRequest {
    @NotBlank
    @Size(min = 10,max = 200)
    private String description;

    private QuestionStatus questionStatus;
    private int patientAge;

    private PatientType patientType;
    private Gender patientGender;

    private float weight;
//    @NotBlank
    private String diagnosis;
//    @NotBlank
    private String currentMedication;

    private String concurrentMedication;

    private String allergies;

    private String otherInformation;
    @NotBlank
    private String responseUrgency;
    @NotBlank
    private String userUuid;

}
