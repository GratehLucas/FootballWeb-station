package com.wn.mapper;

import com.wn.entity.ExchangeItem;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ExchangeItemMapper {
    List<ExchangeItem> findAll();
    ExchangeItem findById(Long id);
}
