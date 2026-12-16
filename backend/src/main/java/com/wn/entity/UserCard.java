package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserCard {
    private Long id;
    private Long userId;
    private Long cardId;
    private Integer quantity;
    private LocalDateTime createdTime;
}
