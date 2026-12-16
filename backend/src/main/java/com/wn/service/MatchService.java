package com.wn.service;

import com.wn.entity.Match;
import java.util.List;

public interface MatchService {
    List<Match> getUpcomingMatches();
    List<Match> getMatchList(String league, String status);
    Match getMatchById(Long id);
    void syncMatchesFromApi();  // 手动同步API数据
}
