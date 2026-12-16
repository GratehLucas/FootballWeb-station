// MatchMapper.java
package com.wn.mapper;

import com.wn.entity.Match;
import com.wn.entity.TeamStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface MatchMapper {

    Match findById(@Param("id") Long id);

    List<Match> findByLeagueType(@Param("leagueType") String leagueType);

    List<Match> findUpcoming();

    int insert(Match match);

    int update(Match match);

    List<Match> findAll();

    Match findByApiId(@Param("apiId") String apiId);

    Match findByMatchDateAndTeams(@Param("matchDate") LocalDate matchDate,
                                  @Param("team1") String team1,
                                  @Param("team2") String team2);

    // 获取所有球队列表
    List<String> findAllTeams();

    // 获取球队历史统计
    TeamStats getTeamStats(@Param("teamName") String teamName);

    // 获取两队历史交锋记录
    Map<String, Object> getHeadToHead(@Param("team1") String team1,
                                      @Param("team2") String team2);

    // 获取联赛平均进球数
    Double getLeagueAvgGoals();

    // 获取积分榜
    List<Map<String, Object>> getStandings();

    // ========== 新增方法（用于比赛预测重构） ==========

    /**
     * 获取所有联赛列表
     */
    List<String> findAllLeagues();

    /**
     * 按联赛获取球队列表
     */
    List<String> findTeamsByLeague(@Param("league") String league);

    /**
     * 获取球队所属联赛
     */
    String findLeagueByTeam(@Param("teamName") String teamName);

    /**
     * 获取联赛近期比赛（最近N场）
     */
    List<Match> findRecentMatchesByLeague(@Param("league") String league, @Param("limit") Integer limit);

    /**
     * 获取球队近期状态（最近N场比赛结果）
     */
    List<Map<String, Object>> getTeamRecentForm(@Param("teamName") String teamName, @Param("limit") Integer limit);

    /**
     * 获取球队对阵不同强度对手的调整统计（用于更准确的实力评估）
     */
    Map<String, Object> getTeamStrengthAdjustedStats(@Param("teamName") String teamName);
}
