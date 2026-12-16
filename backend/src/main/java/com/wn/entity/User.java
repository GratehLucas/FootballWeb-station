package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String email;
    private String password;
    private String username;
    private String avatar;
    private String signature;
    private String tags;
    private String role;
    private Integer points;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String favoriteTeam;  // 喜爱的球队
}
