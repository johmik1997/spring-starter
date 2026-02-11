package starterProject.starter.Controller.Question;


import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import starterProject.starter.Dto.Request.Question.AcademicQuestionRequest;
import starterProject.starter.Dto.Response.Question.AcademicQuestionResponse;
import starterProject.starter.Service.User.QuestionService;

@RestController
@RequestMapping("academic")

public class AcademicQuestionController {
    private final QuestionService questionService;

    public AcademicQuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/create/{userUuid}")
    @PreAuthorize("hasRole('ROLE_create_questions')")
    public AcademicQuestionResponse createAcademicQuestion(@PathVariable("userUuid") String userUuid, @RequestBody AcademicQuestionRequest academicQuestionRequest){
        return questionService.createAcademicQuestion(userUuid, academicQuestionRequest);
    }

}
