package com.wn.service.impl;

import com.wn.entity.PointsRecord;
import com.wn.entity.User;
import com.wn.mapper.PointsRecordMapper;
import com.wn.mapper.UserMapper;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PointsServiceImpl implements PointsService {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public ResponseEntity addPoints(Long userId, Integer points, String type, String description) {
        recordPoints(userId, points, type, description);
        userMapper.addPoints(userId, points);
        return ResponseEntity.ok().msg("积分操作成功");
    }

    @Override
    public void recordPoints(Long userId, Integer points, String type, String description) {
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(points);
        record.setType(type);
        record.setDescription(description);
        pointsRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public ResponseEntity deductPoints(Long userId, Integer points, String type, String description) {
        // 1. 检查用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }

        // 2. 检查积分是否足够
        if (user.getPoints() < points) {
            return ResponseEntity.error().msg("积分不足，需要 " + points + " 积分");
        }

        // 3. 原子扣除，避免并发请求造成负积分
        if (userMapper.deductPoints(userId, points) != 1) {
            return ResponseEntity.error().msg("积分不足，需要 " + points + " 积分");
        }
        recordPoints(userId, -points, type, description);

        return ResponseEntity.ok().msg("扣除 " + points + " 积分成功");
    }

    @Override
    public ResponseEntity getPointsHistory(Long userId) {
        List<PointsRecord> records = pointsRecordMapper.findByUserId(userId);
        return ResponseEntity.ok(records);
    }

    @Override
    public ResponseEntity getUserPoints(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("points", user.getPoints());
        return ResponseEntity.ok(result);
    }
}
