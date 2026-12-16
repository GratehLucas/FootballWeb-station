package com.wn.mapper;

import com.wn.entity.DailyCheckin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DailyCheckinMapper {

    DailyCheckin findTodayByUserId(@Param("userId") Long userId);

    int insert(@Param("userId") Long userId);
}
