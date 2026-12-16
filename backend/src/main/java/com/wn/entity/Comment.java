package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private String content;
    private Long userId;
    private Long postId;
    private LocalDateTime createdTime;
    private String userName;
    private String userAvatar;
}
