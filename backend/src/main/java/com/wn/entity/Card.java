package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Card {
    private Long id;
    private String name;
    private String team;
    private String position;
    private String num;
    private String rarity;
    private Integer speed;
    private Integer shooting;
    private Integer defense;
    private Integer dribbling;
    private Integer passing;
    private Integer status;
    private LocalDateTime createdTime;
}
