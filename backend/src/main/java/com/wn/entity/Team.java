package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Team {
    private Long id;
    private String name;
    private String league;
    private String logo;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdTime;
}
