package com.wn.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.wn.entity.Match;
import com.wn.mapper.MatchMapper;
import com.wn.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class MatchServiceImpl implements MatchService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MatchMapper matchMapper;

    @Autowired
    private RestTemplate restTemplate;

    // 聚合数据API配置
    private static final String API_KEY = System.getenv("JUHE_FOOTBALL_API_KEY");
    private static final String API_URL = "https://apis.juhe.cn/fapig/football/query";

    @Override
    public List<Match> getUpcomingMatches() {
        return matchMapper.findUpcoming();
    }

    @Override
    @Cacheable(value = "matches", key = "#league + '_' + #status")
    public List<Match> getMatchList(String league, String status) {
        if (league != null && !league.isEmpty()) {
            return matchMapper.findByLeagueType(league);
        }
        return matchMapper.findAll();
    }

    @Override
    public Match getMatchById(Long id) {
        return matchMapper.findById(id);
    }

    @Override
    @CacheEvict(value = "matches", allEntries = true)
    public void syncMatchesFromApi() {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("JUHE_FOOTBALL_API_KEY is not configured");
        }
        System.out.println("开始从聚合API同步比赛数据...");

        // API要求的联赛类型参数
        Map<String, String> leagueMap = new HashMap<>();
        leagueMap.put("英超", "yingchao");
        leagueMap.put("西甲", "xijia");
        leagueMap.put("意甲", "yijia");
        leagueMap.put("德甲", "dejia");
        leagueMap.put("法甲", "fajia");
        leagueMap.put("中超", "zhongchao");
        leagueMap.put("江苏城市足球联赛", "jiangsu");

        for (Map.Entry<String, String> entry : leagueMap.entrySet()) {
            String leagueName = entry.getKey();
            String leagueParam = entry.getValue();

            try {
                String url = UriComponentsBuilder.fromHttpUrl(API_URL)
                        .queryParam("key", API_KEY)
                        .queryParam("type", leagueParam)
                        .build()
                        .toUriString();

                System.out.println("请求 " + leagueName + " 联赛: " + url);

                String result = restTemplate.getForObject(url, String.class);
                System.out.println(leagueName + " 返回: " + result);

                parseAndSaveMatches(result, leagueName);

            } catch (Exception e) {
                System.err.println("同步 " + leagueName + " 失败: " + e.getMessage());
            }
        }

        System.out.println("同步完成！");
    }

    private void parseAndSaveMatches(String result, String leagueName) {
        try {
            JsonNode json = objectMapper.readTree(result);
            int errorCode = json.get("error_code").asInt();

            if (errorCode != 0) {
                System.out.println("API调用失败: " + json.get("reason").asText());
                return;
            }

            JsonNode resultNode = json.get("result");
            if (resultNode == null) {
                System.out.println(leagueName + " 没有获取到比赛数据");
                return;
            }

            // 关键修复：获取 matchs 数组
            JsonNode matchsArray = resultNode.get("matchs");
            if (matchsArray == null || !matchsArray.isArray() || matchsArray.size() == 0) {
                System.out.println(leagueName + " 没有比赛数据 (matchs 字段为空)");
                return;
            }

            System.out.println(leagueName + " 找到 " + matchsArray.size() + " 个比赛日的数据");

            // 遍历每个比赛日
            for (JsonNode matchDay : matchsArray) {
                String date = matchDay.get("date").asText(); // 比赛日期，如 "2026-05-18"
                JsonNode listNode = matchDay.get("list");

                if (listNode == null || !listNode.isArray()) {
                    continue;
                }

                // 遍历当天的每一场比赛
                for (JsonNode m : listNode) {
                    Match match = new Match();
                    match.setLeagueName(leagueName);
                    match.setLeagueType(getLeagueTypeCode(leagueName));
                    match.setMatchDate(java.time.LocalDate.parse(date));
                    match.setTimeStart(m.get("time_start").asText());

                    match.setTeam1(m.get("team1").asText());
                    match.setTeam2(m.get("team2").asText());

                    // 处理比分，如果为 "-" 则设为空
                    String homeScore = m.get("team1_score").asText();
                    String awayScore = m.get("team2_score").asText();
                    match.setTeam1Score("-".equals(homeScore) ? null : homeScore);
                    match.setTeam2Score("-".equals(awayScore) ? null : awayScore);

                    // 处理状态，API的status可能是 "1"(未开赛), "3"(完赛), "4"(延期)
                    String statusStr = m.get("status").asText();
                    int statusInt = convertStatus(statusStr);
                    match.setStatus(statusInt);
                    match.setStatusText(m.get("status_text").asText()); // 直接用API的文本

                    // 可以考虑用 API 的比赛 ID 作为唯一标识，如果API提供了且你数据库有 api_id 字段
                    // match.setApiId(m.get("id").asText());

                    // 检查是否已存在（如果比赛没有全局唯一ID，可以用日期+主客队作为组合键）
                    // 这里简单处理：按日期+主客队查询，避免重复插入
                    Match existing = matchMapper.findByMatchDateAndTeams(match.getMatchDate(), match.getTeam1(), match.getTeam2());
                    if (existing != null) {
                        match.setId(existing.getId());
                        matchMapper.update(match);
                        System.out.println("更新比赛: " + match.getTeam1() + " vs " + match.getTeam2() + " (" + date + ")");
                    } else {
                        matchMapper.insert(match);
                        System.out.println("新增比赛: " + match.getTeam1() + " vs " + match.getTeam2() + " (" + date + ")");
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("解析比赛数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 添加一个辅助方法，把API的状态码转成你们系统用的
    private int convertStatus(String apiStatus) {
        if ("1".equals(apiStatus)) return 0; // 未开赛
        if ("2".equals(apiStatus)) return 1; // 进行中 (API可能没有直接对应的)
        if ("3".equals(apiStatus)) return 2; // 已结束
        if ("4".equals(apiStatus)) return 3; // 延期 (可以作为特殊状态)
        return 0; // 默认未开赛
    }

    /**
     * 获取联赛类型代码（存储到数据库）
     */
    private String getLeagueTypeCode(String leagueName) {
        switch (leagueName) {
            case "英超": return "premier";
            case "西甲": return "la_liga";
            case "意甲": return "serie_a";
            case "德甲": return "bundesliga";
            case "法甲": return "ligue_1";
            case "中超": return "csl";
            default: return "other";
        }
    }

    private String getStatusText(int status) {
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "未知";
        }
    }

    /**
     * 根据联赛名称获取联赛类型
     */
    private String getLeagueType(String leagueName) {
        if (leagueName == null) return "other";
        if (leagueName.contains("英超")) return "premier";
        if (leagueName.contains("西甲")) return "la_liga";
        if (leagueName.contains("意甲")) return "serie_a";
        if (leagueName.contains("德甲")) return "bundesliga";
        if (leagueName.contains("法甲")) return "ligue_1";
        if (leagueName.contains("中超")) return "csl";
        return "other";
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "未知";
        }
    }
}
