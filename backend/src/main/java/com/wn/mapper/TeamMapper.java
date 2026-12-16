package com.wn.mapper;

import com.wn.entity.Team;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TeamMapper {

    List<Team> findAll();

    Team findById(@Param("id") Long id);

    List<Team> findByLeague(@Param("league") String league);
}
