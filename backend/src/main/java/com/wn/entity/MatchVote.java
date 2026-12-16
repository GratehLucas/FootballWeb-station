package com.wn.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MatchVote {
    private Long id;
    private Long userId;
    private Long matchId;
    private String voteTeam;
    private LocalDateTime createdTime;
}
