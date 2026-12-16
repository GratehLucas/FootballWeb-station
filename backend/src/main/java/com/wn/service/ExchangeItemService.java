package com.wn.service;

import com.wn.entity.ExchangeItem;
import java.util.List;
import com.wn.utils.ResponseEntity;

public interface ExchangeItemService {
    List<ExchangeItem> getList();
    ResponseEntity redeem(Long userId, Long itemId);
}
