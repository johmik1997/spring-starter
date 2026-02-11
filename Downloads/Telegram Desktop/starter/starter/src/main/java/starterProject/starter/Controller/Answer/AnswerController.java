package starterProject.starter.Controller.Answer;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import starterProject.starter.Dto.Request.Answer.AnswerRequest;
import starterProject.starter.Dto.Response.Answer.AnswerResponse;
import starterProject.starter.Service.User.AnswerService;

import java.util.List;

@RestController
@RequestMapping("answers")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }
    @PreAuthorize("hasAuthority('ROLE_create_answers')")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createAnswer(
            @RequestPart("answerDescription") String answerDescription,
            @RequestPart(value = "answerDetailFile", required = false) MultipartFile answerDetailFile,
            @RequestPart("userUuid") String userUuid,
            @RequestPart("questionUuid") String questionUuid) {

        AnswerRequest answerRequest = new AnswerRequest();
        answerRequest.setAnswerDescription(answerDescription);
        answerRequest.setAnswerDetailFile(answerDetailFile);
        answerRequest.setUserUuid(userUuid);
        answerRequest.setQuestionUuid(questionUuid);

        return answerService.save(answerRequest);
    }

    @GetMapping("/get/All")
    public List<AnswerResponse> getAll(){

        return answerService.getAll();

    }
}