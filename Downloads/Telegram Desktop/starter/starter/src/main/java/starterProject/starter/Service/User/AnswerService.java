package starterProject.starter.Service.User;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import starterProject.starter.Dto.Request.Answer.AnswerRequest;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;

import java.util.List;


public interface AnswerService {
    ResponseEntity<?> save(AnswerRequest answerRequest);

    List<AnswerResponse> getAll();

}
