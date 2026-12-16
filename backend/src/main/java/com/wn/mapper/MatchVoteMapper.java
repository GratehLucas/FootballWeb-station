package com.wn.mapper;

import com.wn.entity.MatchVote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface MatchVoteMapper {

    MatchVote findByUserAndMatch(@Param("userId") Long userId, @Param("matchId") Long matchId);

    int insert(MatchVote vote);

    List<Map<String, Object>> getVoteStats(@Param("matchId") Long matchId);

    List<Map<String, Object>> findByUserId(@Param("userId") Long userId);
}
