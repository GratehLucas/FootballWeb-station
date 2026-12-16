package com.wn.service.impl;

import com.wn.entity.QuizQuestion;
import com.wn.mapper.QuizQuestionMapper;
import com.wn.service.QuizQuestionService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class QuizQuestionServiceImpl implements QuizQuestionService {

    @Autowired
    private QuizQuestionMapper quizQuestionMapper;

    @Override
    public List<QuizQuestion> getAllQuestions() {
        return quizQuestionMapper.findAllEnabled();
    }

    @Override
    public ResponseEntity addQuestion(QuizQuestion question) {
        question.setStatus(1);
        int result = quizQuestionMapper.insert(question);
        if (result > 0) {
            return ResponseEntity.ok().msg("添加成功");
        }
        return ResponseEntity.error().msg("添加失败");
    }

    @Override
    public ResponseEntity updateQuestion(QuizQuestion question) {
        int result = quizQuestionMapper.update(question);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }

    @Override
    public ResponseEntity deleteQuestion(Long id) {
        int result = quizQuestionMapper.deleteById(id);
        if (result > 0) {
            return ResponseEntity.ok().msg("删除成功");
        }
        return ResponseEntity.error().msg("删除失败");
    }
}
