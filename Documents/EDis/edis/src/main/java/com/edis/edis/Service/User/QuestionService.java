package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.Question.AcademicQuestionRequest;
import com.edis.edis.Dto.Request.Question.QuestionRequest;
import com.edis.edis.Dto.Response.Question.AcademicQuestionResponse;
import com.edis.edis.Dto.Response.Question.QuestionResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface QuestionService {

    ResponseEntity<?>Save(QuestionRequest questionrequest);
    List<QuestionResponse> getQuestion(String userUuid);
    List <QuestionResponse> getUserWithSameProviderQuestion(String userUuid);
    List <QuestionResponse> getUserWithSameProviderQuestionRecent(String userUuid);
    List <QuestionResponse> getRecentQuestions(String userUuid);
    QuestionResponse getQuestionDetail(String  questionUuid);
    ResponseEntity<?> deleteQuestion(String questionUuid);
    QuestionResponse updateQuestion(String questionUuid,QuestionRequest questionRequest);
    AcademicQuestionResponse createAcademicQuestion(String userUuid, AcademicQuestionRequest academicQuestionRequest);
}
