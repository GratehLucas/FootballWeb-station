package com.wn.mapper;

import com.wn.entity.UserCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserCardMapper {

    List<UserCard> findByUserId(@Param("userId") Long userId);

    List<Map<String, Object>> getUserCardsWithDetail(@Param("userId") Long userId);

    UserCard findByUserAndCard(@Param("userId") Long userId, @Param("cardId") Long cardId);

    int insert(UserCard userCard);

    int incrementQuantity(@Param("userId") Long userId, @Param("cardId") Long cardId);

    int getCardCountByUserId(@Param("userId") Long userId);

    int getRareCardCountByUserId(@Param("userId") Long userId, @Param("rarity") String rarity);
}
