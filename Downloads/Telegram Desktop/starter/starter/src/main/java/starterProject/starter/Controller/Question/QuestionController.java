package starterProject.starter.Controller.Question;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import starterProject.starter.Dto.Request.Question.QuestionRequest;
import starterProject.starter.Dto.Response.Question.QuestionResponse;
import starterProject.starter.Service.User.QuestionService;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/question")
public class QuestionController {
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/create")
  @PreAuthorize("hasRole('ROLE_create_questions')")
    public ResponseEntity<?> createQuestions(@Valid @RequestBody QuestionRequest questionRequest) {
        return questionService.Save(questionRequest);
    }

    @GetMapping(path = "user/{userUuid}")
    @PreAuthorize("hasRole('ROLE_view_questions')")
    public List<QuestionResponse> getQuestion(@PathVariable String userUuid) {
        return  questionService.getQuestion(userUuid);
    }

    @GetMapping(path = "/by-user/{userUuid}")
    @PreAuthorize("hasRole('ROLE_view_questions')")
    public  List<QuestionResponse> getTheSameProviderQuestion(@PathVariable String userUuid){
        return questionService.getUserWithSameProviderQuestion(userUuid);
    }

    @GetMapping(path = "/by-user/recent/{userUuid}")
    @PreAuthorize("hasRole('ROLE_view_questions')")
    public  List<QuestionResponse> getTheSameProviderQuestionRecent(@PathVariable String userUuid){
        return questionService.getUserWithSameProviderQuestionRecent(userUuid);
    }

    @GetMapping(path = "/recent/user/{userUuid}")
    @PreAuthorize("hasRole('ROLE_view_questions')")
    public List <QuestionResponse> getRecentQuestions(String userUuid){
        return questionService.getRecentQuestions(userUuid);
    }
    @GetMapping(path = "/details/{questionUuid}")
    @PreAuthorize("hasRole('ROLE_view_questions')")
    public QuestionResponse getQuestionsDetail(@PathVariable String questionUuid){
        return questionService.getQuestionDetail(questionUuid);
    }
    @DeleteMapping("/delete/{questionUuid}")
    @PreAuthorize("hasRole('ROLE_delete_question')")
    public ResponseEntity<?> deleteQuestion(@PathVariable String questionUuid){
        return questionService.deleteQuestion(questionUuid);
    }
    @PutMapping("/update/{questionUuid}")
    @PreAuthorize("hasRole('ROLE_update_question')")
    public QuestionResponse updateQuestion(@PathVariable String questionUuid ,
    @RequestBody QuestionRequest questionRequest){
        return questionService.updateQuestion(questionUuid,questionRequest);
    }
}