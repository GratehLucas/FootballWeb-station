package com.wn.controller;

import com.wn.entity.QuizQuestion;
import com.wn.service.QuizQuestionService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@CrossOrigin
public class QuizController {

    @Autowired
    private QuizQuestionService quizQuestionService;

    @GetMapping("/questions")
    public ResponseEntity getQuestions() {
        List<QuizQuestion> questions = quizQuestionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }
}
