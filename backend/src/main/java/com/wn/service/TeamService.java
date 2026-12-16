package com.wn.service;

import com.wn.entity.Team;
import java.util.List;

public interface TeamService {
    List<Team> getAllTeams();
    Team getTeamById(Long id);
    List<Team> getTeamsByLeague(String league);
}
