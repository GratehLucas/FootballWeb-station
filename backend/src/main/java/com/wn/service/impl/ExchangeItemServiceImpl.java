package com.wn.service.impl;

import com.wn.entity.ExchangeItem;
import com.wn.mapper.ExchangeItemMapper;
import com.wn.service.ExchangeItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.wn.mapper.UserMapper;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExchangeItemServiceImpl implements ExchangeItemService {

    @Autowired
    private ExchangeItemMapper exchangeItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public List<ExchangeItem> getList() {
        return exchangeItemMapper.findAll();
    }

    @Override
    @Transactional
    public ResponseEntity redeem(Long userId, Long itemId) {
        ExchangeItem item = exchangeItemMapper.findById(itemId);
        if (item == null || !Integer.valueOf(1).equals(item.getStatus())) {
            return ResponseEntity.error().msg("兑换商品不存在或已下架");
        }
        if (item.getCost() == null || item.getCost() <= 0) {
            return ResponseEntity.error().msg("兑换商品积分配置无效");
        }
        if (userMapper.deductPoints(userId, item.getCost()) != 1) {
            return ResponseEntity.error().msg("积分不足，需要 " + item.getCost() + " 积分");
        }
        pointsService.recordPoints(userId, -item.getCost(), "EXCHANGE", "兑换：" + item.getTitle());
        return ResponseEntity.ok().msg("兑换成功");
    }
}
