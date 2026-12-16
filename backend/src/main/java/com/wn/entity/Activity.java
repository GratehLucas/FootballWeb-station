package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Activity {
    private Long id;
    private String title;
    private String description;
    private String icon;
    private String tag;
    private String link;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdTime;
}
