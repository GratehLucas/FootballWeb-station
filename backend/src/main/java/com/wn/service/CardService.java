package com.wn.service;

import com.wn.utils.ResponseEntity;
import java.util.Map;

public interface CardService {
    ResponseEntity getAllCards();
    ResponseEntity getCardsByRarity(String rarity);
    ResponseEntity getUserCards(Long userId);
    ResponseEntity drawPack(Long userId);
}
