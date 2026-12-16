package com.wn.entity;

import lombok.Data;

@Data
public class TeamStats {
    private String teamName;
    private Integer totalMatches;
    private Integer wins;
    private Integer draws;
    private Integer losses;
    private Double winRate;
    private Integer goalsScored;
    private Integer goalsConceded;
    private Integer goalDifference;
}
