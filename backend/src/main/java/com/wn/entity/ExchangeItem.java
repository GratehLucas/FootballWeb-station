package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExchangeItem {
    private Long id;
    private String title;
    private String description;
    private String icon;
    private Integer cost;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdTime;
}
