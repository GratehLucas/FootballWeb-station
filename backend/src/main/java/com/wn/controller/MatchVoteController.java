package com.wn.controller;

import com.wn.service.MatchVoteService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/vote")
@CrossOrigin
public class MatchVoteController {

    @Autowired
    private MatchVoteService matchVoteService;

    @PostMapping("/do")
    public ResponseEntity vote(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        if (userId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (body.get("matchId") == null || body.get("voteTeam") == null)
            return ResponseEntity.error().msg("请填写投票信息");
        Long matchId = ((Number) body.get("matchId")).longValue();
        String voteTeam = (String) body.get("voteTeam");
        return matchVoteService.vote(userId, matchId, voteTeam);
    }

    @GetMapping("/status")
    public ResponseEntity getVoteStatus(@RequestParam(required = false) Long userId,
                                        @RequestParam Long matchId,
                                        HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        return currentUserId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : matchVoteService.getVoteStatus(currentUserId, matchId);
    }

    @GetMapping("/stats/{matchId}")
    public ResponseEntity getVoteStats(@PathVariable Long matchId) {
        return matchVoteService.getVoteStats(matchId);
    }

    @GetMapping("/upcoming")
    public ResponseEntity getUpcomingMatches() {
        return matchVoteService.getUpcomingMatches();
    }

    @GetMapping("/my")
    public ResponseEntity getMyVotes(HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : matchVoteService.getMyVotes(userId);
    }
}
