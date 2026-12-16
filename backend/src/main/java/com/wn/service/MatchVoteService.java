package com.wn.service;

import com.wn.utils.ResponseEntity;

public interface MatchVoteService {

    ResponseEntity vote(Long userId, Long matchId, String voteTeam);

    ResponseEntity getVoteStatus(Long userId, Long matchId);

    ResponseEntity getVoteStats(Long matchId);

    ResponseEntity getUpcomingMatches();

    ResponseEntity getMyVotes(Long userId);
}
