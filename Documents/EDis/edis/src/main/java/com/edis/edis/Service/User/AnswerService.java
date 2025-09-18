package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.Answer.AnswerRequest;
import com.edis.edis.Dto.Response.Answer.AnswerResponse;
import org.springframework.http.ResponseEntity;


import java.util.List;


public interface AnswerService {
    ResponseEntity<?> save(AnswerRequest answerRequest);

    List<AnswerResponse> getAll();

}
