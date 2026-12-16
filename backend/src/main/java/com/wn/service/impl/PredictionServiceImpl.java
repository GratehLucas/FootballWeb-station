package com.wn.service.impl;

import com.wn.entity.Match;
import com.wn.entity.TeamStats;
import com.wn.mapper.MatchMapper;
import com.wn.service.PredictionService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class PredictionServiceImpl implements PredictionService {

    @Autowired
    private MatchMapper matchMapper;

    @Override
    public ResponseEntity getAllTeams() {
        List<String> teams = matchMapper.findAllTeams();
        return ResponseEntity.ok(teams);
    }

    @Override
    public ResponseEntity getTeamsByLeague(String league) {
        List<String> teams = matchMapper.findTeamsByLeague(league);
        if (teams == null || teams.isEmpty()) {
            return ResponseEntity.ok().data(new ArrayList<>()).msg("该联赛暂无球队数据");
        }
        return ResponseEntity.ok(teams);
    }

    @Override
    public ResponseEntity getLeagues() {
        List<String> leagues = matchMapper.findAllLeagues();
        return ResponseEntity.ok(leagues);
    }

    @Override
    public ResponseEntity getRecommendedMatches(Integer perLeague) {
        List<String> leagues = matchMapper.findAllLeagues();
        List<Map<String, Object>> recommendations = new ArrayList<>();

        for (String league : leagues) {
            List<Match> recentMatches = matchMapper.findRecentMatchesByLeague(league, perLeague);
            for (Match match : recentMatches) {
                Map<String, Object> rec = new HashMap<>();
                rec.put("league", league);
                rec.put("team1", match.getTeam1());
                rec.put("team2", match.getTeam2());
                rec.put("matchDate", match.getMatchDate());
                rec.put("timeStart", match.getTimeStart());
                rec.put("team1Score", match.getTeam1Score());
                rec.put("team2Score", match.getTeam2Score());
                rec.put("status", match.getStatus());
                rec.put("statusText", match.getStatusText());
                rec.put("matchId", match.getId());
                recommendations.add(rec);
            }
        }
        return ResponseEntity.ok(recommendations);
    }

    @Override
    public ResponseEntity predictMatch(String team1, String team2) {
        // 1. 检查两支球队是否在同一联赛
        String league1 = matchMapper.findLeagueByTeam(team1);
        String league2 = matchMapper.findLeagueByTeam(team2);

        if (league1 == null || league2 == null) {
            return ResponseEntity.error().msg("无法获取球队联赛信息");
        }

        if (!league1.equals(league2)) {
            return ResponseEntity.error().msg(
                    "只能预测同一联赛内的比赛，\"" + team1 + "\" 属于 " + league1 + "，\"" + team2 + "\" 属于 "
                            + league2);
        }

        // 2. 获取近期状态（最近5场）
        List<Map<String, Object>> form1 = matchMapper.getTeamRecentForm(team1, 5);
        List<Map<String, Object>> form2 = matchMapper.getTeamRecentForm(team2, 5);

        // 3. 获取交锋历史
        Map<String, Object> h2h = matchMapper.getHeadToHead(team1, team2);

        // 4. 计算状态分
        double formScore1 = calculateFormScore(form1);
        double formScore2 = calculateFormScore(form2);

        // 5. 计算基础胜率
        double totalForm = formScore1 + formScore2;
        double homeWinProb = (formScore1 / totalForm) * 100 * 1.15;
        double awayWinProb = (formScore2 / totalForm) * 100 * 0.9;
        double drawProb = 0;

        // 6. 根据交锋历史调整
        if (h2h != null && h2h.get("total_meetings") != null) {
            long totalMeetings = getLongValue(h2h.get("total_meetings"));
            if (totalMeetings > 0) {
                long team1Wins = getLongValue(h2h.get("team1_wins"));
                long draws = getLongValue(h2h.get("draws"));

                double h2hHomeWinProb = team1Wins * 100.0 / totalMeetings;
                double h2hDrawProb = draws * 100.0 / totalMeetings;

                homeWinProb = homeWinProb * 0.6 + h2hHomeWinProb * 0.4;
                drawProb = (100 - homeWinProb - awayWinProb) * 0.5 + h2hDrawProb * 0.5;
                awayWinProb = 100 - homeWinProb - drawProb;
            } else {
                drawProb = 25;
            }
        } else {
            drawProb = 25;
        }

        // 7. 归一化
        double total = homeWinProb + drawProb + awayWinProb;
        int finalHomeProb = (int) Math.round(homeWinProb / total * 100);
        int finalDrawProb = (int) Math.round(drawProb / total * 100);
        int finalAwayProb = (int) Math.round(awayWinProb / total * 100);

        // 8. 预测结果
        String predictedResult;
        if (finalHomeProb >= finalDrawProb && finalHomeProb >= finalAwayProb) {
            predictedResult = team1 + " 胜";
        } else if (finalAwayProb >= finalHomeProb && finalAwayProb >= finalDrawProb) {
            predictedResult = team2 + " 胜";
        } else {
            predictedResult = "平局";
        }

        // 9. 预期比分
        String expectedScore = calculateExpectedScore(form1, form2);

        // 10. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("team1", team1);
        result.put("team2", team2);
        result.put("homeWinProbability", finalHomeProb);
        result.put("drawProbability", finalDrawProb);
        result.put("awayWinProbability", finalAwayProb);
        result.put("predictedResult", predictedResult);
        result.put("expectedScore", expectedScore);

        return ResponseEntity.ok(result);
    }

    private double calculateFormScore(List<Map<String, Object>> recentMatches) {
        if (recentMatches == null || recentMatches.isEmpty()) {
            return 50.0;
        }

        double score = 0;
        double totalWeight = 0;

        for (int i = 0; i < recentMatches.size(); i++) {
            Map<String, Object> match = recentMatches.get(i);
            String result = (String) match.get("result");

            double weight = 1.0 / (i + 1);
            totalWeight += weight;

            if ("W".equals(result)) {
                score += 100 * weight;
            } else if ("D".equals(result)) {
                score += 50 * weight;
            } else if ("L".equals(result)) {
                score += 10 * weight;
            } else {
                score += 40 * weight;
            }
        }

        return totalWeight > 0 ? score / totalWeight : 50.0;
    }

    private String calculateExpectedScore(List<Map<String, Object>> form1, List<Map<String, Object>> form2) {
        double homeAvg = getAvgGoals(form1);
        double awayAvg = getAvgGoals(form2);

        int homeScore = (int) Math.round(homeAvg);
        int awayScore = (int) Math.round(awayAvg);

        homeScore = Math.min(4, Math.max(0, homeScore));
        awayScore = Math.min(4, Math.max(0, awayScore));

        // 确保不是0:0
        if (homeScore == 0 && awayScore == 0) {
            homeScore = 1;
            awayScore = 1;
        }

        return homeScore + ":" + awayScore;
    }

    private double getAvgGoals(List<Map<String, Object>> form) {
        if (form == null || form.isEmpty()) {
            return 1.2;
        }

        int total = 0;
        int count = 0;

        for (Map<String, Object> match : form) {
            Object goalsFor = match.get("goals_for");
            int goals = getIntValue(goalsFor);
            total += goals;
            count++;
        }

        if (count == 0) return 1.2;
        double avg = (double) total / count;
        return Math.max(0.5, Math.min(3.0, avg));
    }

    private long getLongValue(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        if (obj instanceof BigDecimal) return ((BigDecimal) obj).longValue();
        return 0L;
    }

    private int getIntValue(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Integer) return (Integer) obj;
        if (obj instanceof Long) return ((Long) obj).intValue();
        if (obj instanceof BigDecimal) return ((BigDecimal) obj).intValue();
        return 0;
    }

    @Override
    public ResponseEntity getTeamStats(String teamName) {
        TeamStats stats = matchMapper.getTeamStats(teamName);
        if (stats == null) {
            return ResponseEntity.error().msg("未找到球队: " + teamName);
        }
        return ResponseEntity.ok(stats);
    }

    @Override
    @Cacheable(value = "standings")
    public ResponseEntity getStandings() {
        List<Map<String, Object>> standings = matchMapper.getStandings();
        return ResponseEntity.ok(standings);
    }
}
