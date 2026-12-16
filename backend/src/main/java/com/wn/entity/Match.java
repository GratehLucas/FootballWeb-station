package com.wn.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Match {
    private Long id;
    private String leagueType;
    private String leagueName;
    private LocalDate matchDate;
    private String week;
    private String timeStart;
    private String team1;
    private String team2;
    private String team1Logo;
    private String team2Logo;
    private String team1Score;
    private String team2Score;
    private Integer status;
    private String statusText;
    private String matchStage;
    private LocalDateTime lastSyncTime;
    private String apiId;
}
