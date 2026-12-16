package com.wn.mapper;

import com.wn.entity.QuizQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface QuizQuestionMapper {

    List<QuizQuestion> findAllEnabled();

    QuizQuestion findById(@Param("id") Long id);

    int insert(QuizQuestion question);

    int update(QuizQuestion question);

    int deleteById(@Param("id") Long id);
}
