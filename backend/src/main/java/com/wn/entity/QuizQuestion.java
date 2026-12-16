package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QuizQuestion {
    private Long id;
    private String category;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private Integer correctAnswer;  // 0=A,1=B,2=C,3=D
    private Integer difficulty;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
