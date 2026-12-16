package com.wn.service.impl;

import com.wn.entity.Match;
import com.wn.entity.MatchVote;
import com.wn.mapper.MatchMapper;
import com.wn.mapper.MatchVoteMapper;
import com.wn.service.MatchVoteService;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MatchVoteServiceImpl implements MatchVoteService {

    @Autowired
    private MatchVoteMapper matchVoteMapper;

    @Autowired
    private MatchMapper matchMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public ResponseEntity vote(Long userId, Long matchId, String voteTeam) {
        Match match = matchMapper.findById(matchId);
        if (match == null) {
            return ResponseEntity.error().msg("比赛不存在");
        }
        if (match.getStatus() != 0) {
            return ResponseEntity.error().msg("比赛已开始或已结束");
        }
        if (!match.getTeam1().equals(voteTeam) && !match.getTeam2().equals(voteTeam)) {
            return ResponseEntity.error().msg("投票球队无效");
        }
        MatchVote existVote = matchVoteMapper.findByUserAndMatch(userId, matchId);
        if (existVote != null) {
            return ResponseEntity.error().msg("您已为这场比赛投票");
        }
        MatchVote vote = new MatchVote();
        vote.setUserId(userId);
        vote.setMatchId(matchId);
        vote.setVoteTeam(voteTeam);
        int result = matchVoteMapper.insert(vote);
        if (result > 0) {
            pointsService.addPoints(userId, 3, "VOTE", "比赛投票");
            return ResponseEntity.ok().msg("投票成功，获得3积分");
        }
        return ResponseEntity.error().msg("投票失败");
    }

    @Override
    public ResponseEntity getVoteStatus(Long userId, Long matchId) {
        MatchVote vote = matchVoteMapper.findByUserAndMatch(userId, matchId);
        if (vote != null) {
            return ResponseEntity.ok().data(vote.getVoteTeam());
        }
        return ResponseEntity.ok().data(null);
    }

    @Override
    public ResponseEntity getVoteStats(Long matchId) {
        List<Map<String, Object>> stats = matchVoteMapper.getVoteStats(matchId);
        Map<String, Object> result = new HashMap<>();
        for (Map<String, Object> stat : stats) {
            String team = (String) stat.get("vote_team");
            Integer count = (Integer) stat.get("count");
            result.put(team, count);
        }
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity getUpcomingMatches() {
        List<Match> matches = matchMapper.findUpcoming();
        return ResponseEntity.ok(matches);
    }

    @Override
    public ResponseEntity getMyVotes(Long userId) {
        return ResponseEntity.ok(matchVoteMapper.findByUserId(userId));
    }
}
