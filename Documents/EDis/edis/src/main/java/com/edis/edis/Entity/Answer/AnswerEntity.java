package com.edis.edis.Entity.Answer;

import com.edis.edis.Config.Auditing.Audits.DateAudit;
import com.edis.edis.Entity.Question.QuestionEntity;
import com.edis.edis.Entity.User.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.UUID;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "Answer")
public class AnswerEntity extends DateAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(min = 36, max = 40)
    private String answerUuid = UUID.randomUUID().toString();

    @Size(min = 10,max = 300)
    private String answerDescription;

    private String answerDetailFilePath;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", referencedColumnName = "id", unique = true)
    private QuestionEntity question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;

}
