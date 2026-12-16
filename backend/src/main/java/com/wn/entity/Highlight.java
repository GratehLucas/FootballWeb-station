package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Highlight {
    private Long id;
    private String title;
    private String description;
    private String date;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdTime;
}
