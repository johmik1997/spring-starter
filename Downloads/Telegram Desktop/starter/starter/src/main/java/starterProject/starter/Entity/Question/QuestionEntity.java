package starterProject.starter.Entity.Question;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import starterProject.starter.Config.Auditing.Audits.UserDateAudit;
import starterProject.starter.Entity.Answer.AnswerEntity;
import starterProject.starter.Entity.User.UserEntity;
import starterProject.starter.Enums.Question.PatientType;
import starterProject.starter.Enums.Question.QuestionStatus;
import starterProject.starter.Enums.User.Gender;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "question")
public class QuestionEntity extends UserDateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(min = 36, max = 40)
    private String questionUuid = UUID.randomUUID().toString();

    @Size(min = 10,max = 200)
    private String description;
//    @Enumerated(EnumType.STRING)
    private QuestionStatus questionStatus;

    private int patientAge;
    @Enumerated(EnumType.STRING)
    private PatientType patientType;

    private Gender patientGender;

    private float weight;

    private String diagnosis;

    private String currentMedication;

    private String concurrentMedication;

    private String allergies;

    private String otherInformation;

    private String responseUrgency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;


    @OneToOne(mappedBy = "question", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AnswerEntity answer;


}
