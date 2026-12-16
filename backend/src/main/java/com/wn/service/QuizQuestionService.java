package com.wn.service;

import com.wn.entity.QuizQuestion;
import com.wn.utils.ResponseEntity;
import java.util.List;

public interface QuizQuestionService {
    List<QuizQuestion> getAllQuestions();
    ResponseEntity addQuestion(QuizQuestion question);
    ResponseEntity updateQuestion(QuizQuestion question);
    ResponseEntity deleteQuestion(Long id);
}
