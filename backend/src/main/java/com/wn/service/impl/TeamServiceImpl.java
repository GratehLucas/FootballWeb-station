package com.wn.service.impl;

import com.wn.entity.Team;
import com.wn.mapper.TeamMapper;
import com.wn.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamMapper teamMapper;

    @Override
    public List<Team> getAllTeams() {
        return teamMapper.findAll();
    }

    @Override
    public Team getTeamById(Long id) {
        return teamMapper.findById(id);
    }

    @Override
    public List<Team> getTeamsByLeague(String league) {
        return teamMapper.findByLeague(league);
    }
}
