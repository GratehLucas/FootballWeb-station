package com.wn.controller;

import com.wn.entity.Team;
import com.wn.service.TeamService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team")
@CrossOrigin
public class TeamController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/list")
    public ResponseEntity getTeamList() {
        List<Team> teams = teamService.getAllTeams();
        return ResponseEntity.ok(teams);
    }

    @GetMapping("/{id}")
    public ResponseEntity getTeamById(@PathVariable Long id) {
        Team team = teamService.getTeamById(id);
        if (team == null) {
            return ResponseEntity.error().msg("球队不存在");
        }
        return ResponseEntity.ok(team);
    }

    @GetMapping("/league/{league}")
    public ResponseEntity getTeamsByLeague(@PathVariable String league) {
        List<Team> teams = teamService.getTeamsByLeague(league);
        return ResponseEntity.ok(teams);
    }
}
