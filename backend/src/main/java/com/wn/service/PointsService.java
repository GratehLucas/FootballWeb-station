package com.wn.service;

import com.wn.entity.PointsRecord;
import com.wn.utils.ResponseEntity;

import java.util.List;

public interface PointsService {

    ResponseEntity addPoints(Long userId, Integer points, String type, String description);

    // 新增：扣除积分方法
    ResponseEntity deductPoints(Long userId, Integer points, String type, String description);

    void recordPoints(Long userId, Integer points, String type, String description);

    ResponseEntity getPointsHistory(Long userId);

    ResponseEntity getUserPoints(Long userId);
}
