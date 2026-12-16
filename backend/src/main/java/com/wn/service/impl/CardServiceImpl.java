package com.wn.service.impl;

import com.wn.entity.Card;
import com.wn.entity.User;
import com.wn.entity.UserCard;
import com.wn.mapper.CardMapper;
import com.wn.mapper.UserCardMapper;
import com.wn.mapper.UserMapper;
import com.wn.service.CardService;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class CardServiceImpl implements CardService {

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private UserCardMapper userCardMapper;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private UserMapper userMapper;

    private static final int PACK_COST = 100;

    @Override
    public ResponseEntity getAllCards() {
        List<Card> cards = cardMapper.findAll();
        return ResponseEntity.ok(cards);
    }

    @Override
    public ResponseEntity getCardsByRarity(String rarity) {
        List<Card> cards = cardMapper.findByRarity(rarity);
        return ResponseEntity.ok(cards);
    }

    @Override
    public ResponseEntity getUserCards(Long userId) {
        List<Map<String, Object>> cards = userCardMapper.getUserCardsWithDetail(userId);
        return ResponseEntity.ok(cards);
    }

    @Override
    @Transactional
    public ResponseEntity drawPack(Long userId) {
        //检查用户是否存在及积分是否足够
        User user = userMapper.findById(userId);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        if (user.getPoints() < PACK_COST) {
            return ResponseEntity.error().msg("积分不足，需要 " + PACK_COST + " 积分，当前积分：" + user.getPoints());
        }

        //获取所有卡牌
        List<Card> allCards = cardMapper.findAll();
        if (allCards.isEmpty()) {
            return ResponseEntity.error().msg("暂无卡牌数据");
        }

        //随机！！获得1-3张卡！！！！！
        Random random = new Random();
        int cardCount = random.nextInt(3) + 1;

        List<Map<String, Object>> drawnCards = new ArrayList<>();

        for (int i = 0; i < cardCount; i++) {
            // 按稀有度概率抽卡
            Card card = drawCardByRarity(allCards, random);

            // 保存用户卡牌
            UserCard existing = userCardMapper.findByUserAndCard(userId, card.getId());
            if (existing != null) {
                userCardMapper.incrementQuantity(userId, card.getId());
            } else {
                UserCard userCard = new UserCard();
                userCard.setUserId(userId);
                userCard.setCardId(card.getId());
                userCardMapper.insert(userCard);
            }

            Map<String, Object> cardInfo = new HashMap<>();
            cardInfo.put("cardId", card.getId());
            cardInfo.put("name", card.getName());
            cardInfo.put("rarity", card.getRarity());
            cardInfo.put("team", card.getTeam());
            cardInfo.put("position", card.getPosition());
            drawnCards.add(cardInfo);
        }

        // 扣除积分
        pointsService.deductPoints(userId, PACK_COST, "CARD_PACK", "抽取卡包");

        return ResponseEntity.ok()
                .data(drawnCards)
                .msg("抽卡成功！消耗 " + PACK_COST + " 积分，获得 " + cardCount + " 张卡牌");
    }

    /**
     * 普通(common): 60%, 稀有(rare): 25%, 传奇(legendary): 15%
     */
    private Card drawCardByRarity(List<Card> allCards, Random random) {
        int probability = random.nextInt(100);
        String targetRarity;

        if (probability < 60) {
            targetRarity = "common";
        } else if (probability < 85) {
            targetRarity = "rare";
        } else {
            targetRarity = "legendary";
        }

        List<Card> filteredCards = new ArrayList<>();
        for (Card card : allCards) {
            if (targetRarity.equals(card.getRarity())) {
                filteredCards.add(card);
            }
        }

        if (filteredCards.isEmpty()) {
            return allCards.get(random.nextInt(allCards.size()));
        }
        return filteredCards.get(random.nextInt(filteredCards.size()));
    }
}
