package com.wn.mapper;

import com.wn.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PointsRecordMapper {

    int insert(PointsRecord record);

    List<PointsRecord> findByUserId(@Param("userId") Long userId);
}
