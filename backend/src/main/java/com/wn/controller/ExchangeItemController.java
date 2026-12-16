package com.wn.controller;

import com.wn.entity.ExchangeItem;
import com.wn.service.ExchangeItemService;
import com.wn.utils.ResponseEntity;
import com.wn.utils.RequestAuth;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/exchange")
@CrossOrigin
public class ExchangeItemController {

    @Autowired
    private ExchangeItemService exchangeItemService;

    @GetMapping("/list")
    public ResponseEntity getList() {
        List<ExchangeItem> list = exchangeItemService.getList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/redeem/{itemId}")
    public ResponseEntity redeem(@PathVariable Long itemId, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        return userId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : exchangeItemService.redeem(userId, itemId);
    }
}
