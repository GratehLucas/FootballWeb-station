package com.wn.entity;

import lombok.Data;

@Data
public class ForumCategory {
    private Long id;
    private String name;
    private String code;
    private Integer sortOrder;
}
