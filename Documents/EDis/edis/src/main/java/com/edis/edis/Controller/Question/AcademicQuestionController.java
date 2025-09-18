package com.edis.edis.Controller.Question;


import com.edis.edis.Dto.Request.Question.AcademicQuestionRequest;
import com.edis.edis.Dto.Response.Question.AcademicQuestionResponse;
import com.edis.edis.Service.User.QuestionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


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
