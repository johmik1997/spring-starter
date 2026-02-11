package starterProject.starter.Service.User;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import starterProject.starter.Dto.Request.Question.AcademicQuestionRequest;
import starterProject.starter.Dto.Request.Question.QuestionRequest;
import starterProject.starter.Dto.Response.Question.AcademicQuestionResponse;
import starterProject.starter.Dto.Response.Question.QuestionResponse;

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
