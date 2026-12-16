package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Post {
    private Long id;
    private String title;
    private String content;
    private Long userId;
    private Long categoryId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String authorName;   // 作者用户名
    private String authorAvatar; // 作者头像
    private Integer commentCount;
    private Integer authorPoints;
    private Integer authorPostCount;
}
