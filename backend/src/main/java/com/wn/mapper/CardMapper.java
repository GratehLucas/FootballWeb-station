package com.wn.mapper;

import com.wn.entity.Card;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CardMapper {

    List<Card> findAll();

    List<Card> findByRarity(@Param("rarity") String rarity);

    Card findById(@Param("id") Long id);

    int insert(Card card);
}
