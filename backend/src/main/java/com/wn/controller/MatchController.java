package com.wn.controller;

import com.wn.entity.Match;
import com.wn.service.MatchService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/match")
@CrossOrigin
public class MatchController {

    @Autowired
    private MatchService matchService;

    /**
     * 获取比赛列表（首页用：即将开始的比赛）
     */
    @GetMapping("/upcoming")
    public ResponseEntity getUpcomingMatches() {
        List<Match> matches = matchService.getUpcomingMatches();
        return ResponseEntity.ok(matches);
    }

    /**
     * 获取比赛列表（赛事中心用：支持筛选）
     */
    @GetMapping("/list")
    public ResponseEntity getMatchList(
            @RequestParam(required = false) String league,
            @RequestParam(required = false) String status) {
        List<Match> matches = matchService.getMatchList(league, status);
        return ResponseEntity.ok(matches);
    }

    /**
     * 获取比赛详情
     */
    @GetMapping("/{id}")
    public ResponseEntity getMatchDetail(@PathVariable Long id) {
        Match match = matchService.getMatchById(id);
        if (match == null) {
            return ResponseEntity.error().msg("比赛不存在");
        }
        return ResponseEntity.ok(match);
    }
    /**
     * 手动同步比赛数据（调用聚合API）
     */
    @GetMapping("/sync")
    public ResponseEntity syncMatches(HttpServletRequest request) {
        if (!RequestAuth.isAdmin(request)) return ResponseEntity.error().code(403).msg("需要管理员权限");
        try {
            matchService.syncMatchesFromApi();
            return ResponseEntity.ok().msg("同步成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.error().msg("同步失败: " + e.getMessage());
        }
    }
}
