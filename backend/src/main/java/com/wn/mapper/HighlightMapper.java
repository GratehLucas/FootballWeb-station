package com.wn.mapper;

import com.wn.entity.Highlight;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface HighlightMapper {
    List<Highlight> findAll();  // 只查 status=1 的

    List<Highlight> findAllAdmin();  // 新增：查所有

    Highlight findById(@Param("id") Long id);

    int insert(Highlight highlight);

    int update(Highlight highlight);

    int deleteById(@Param("id") Long id);
}
