// PredictionService.java
package com.wn.service;

import com.wn.utils.ResponseEntity;

public interface PredictionService {
    ResponseEntity predictMatch(String team1, String team2);
    ResponseEntity getTeamStats(String teamName);
    ResponseEntity getStandings();
    ResponseEntity getAllTeams();

    // 新增方法
    ResponseEntity getTeamsByLeague(String league);
    ResponseEntity getLeagues();
    ResponseEntity getRecommendedMatches(Integer perLeague);
}
