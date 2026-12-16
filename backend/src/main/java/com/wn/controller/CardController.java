package com.wn.controller;

import com.wn.service.CardService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/card")
@CrossOrigin
public class CardController {

    @Autowired
    private CardService cardService;

    @GetMapping("/list")
    public ResponseEntity getAllCards() {
        return cardService.getAllCards();
    }

    @GetMapping("/list/{rarity}")
    public ResponseEntity getCardsByRarity(@PathVariable String rarity) {
        return cardService.getCardsByRarity(rarity);
    }

    @GetMapping("/my")
    public ResponseEntity getUserCards(@RequestParam(required = false) Long userId, HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        return currentUserId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : cardService.getUserCards(currentUserId);
    }

    @PostMapping("/draw")
    public ResponseEntity drawPack(@RequestBody(required = false) Map<String, Long> body, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        if (userId == null) {
            return ResponseEntity.error().code(401).msg("请先登录");
        }
        return cardService.drawPack(userId);
    }
}
