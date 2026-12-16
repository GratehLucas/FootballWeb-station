// PredictionController.java
package com.wn.controller;

import com.wn.service.PredictionService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/predict")
@CrossOrigin
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @GetMapping("/match")
    public ResponseEntity predictMatch(
            @RequestParam String team1,
            @RequestParam String team2) {
        // 参数校验
        if (team1 == null || team1.trim().isEmpty() ||
                team2 == null || team2.trim().isEmpty()) {
            return ResponseEntity.error().msg("球队名称不能为空");
        }
        if (team1.equals(team2)) {
            return ResponseEntity.error().msg("主队和客队不能相同");
        }
        return predictionService.predictMatch(team1.trim(), team2.trim());
    }

    @GetMapping("/team/{teamName}")
    public ResponseEntity getTeamStats(@PathVariable String teamName) {
        return predictionService.getTeamStats(teamName);
    }

    @GetMapping("/standings")
    public ResponseEntity getStandings() {
        return predictionService.getStandings();
    }

    @GetMapping("/teams")
    public ResponseEntity getAllTeams() {
        return predictionService.getAllTeams();
    }

    // 新增：按联赛获取球队
    @GetMapping("/teams/byLeague")
    public ResponseEntity getTeamsByLeague(@RequestParam String league) {
        return predictionService.getTeamsByLeague(league);
    }

    // 新增：获取所有联赛列表
    @GetMapping("/leagues")
    public ResponseEntity getLeagues() {
        return predictionService.getLeagues();
    }

    // 新增：获取联赛近期推荐比赛
    @GetMapping("/recommended")
    public ResponseEntity getRecommendedMatches(@RequestParam(defaultValue = "2") Integer perLeague) {
        return predictionService.getRecommendedMatches(perLeague);
    }
}
