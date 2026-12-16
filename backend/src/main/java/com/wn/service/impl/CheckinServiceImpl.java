package com.wn.service.impl;

import com.wn.entity.DailyCheckin;
import com.wn.mapper.DailyCheckinMapper;
import com.wn.service.CheckinService;
import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CheckinServiceImpl implements CheckinService {

    @Autowired
    private DailyCheckinMapper dailyCheckinMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public ResponseEntity checkin(Long userId) {
        DailyCheckin todayCheckin = dailyCheckinMapper.findTodayByUserId(userId);
        if (todayCheckin != null) {
            return ResponseEntity.error().msg("今日已签到");
        }
        int result = dailyCheckinMapper.insert(userId);
        if (result > 0) {
            pointsService.addPoints(userId, 10, "CHECKIN", "每日签到");
            return ResponseEntity.ok().msg("签到成功，获得10积分");
        }
        return ResponseEntity.error().msg("签到失败");
    }

    @Override
    public ResponseEntity getCheckinStatus(Long userId) {
        DailyCheckin todayCheckin = dailyCheckinMapper.findTodayByUserId(userId);
        if (todayCheckin != null) {
            return ResponseEntity.ok().msg("今日已签到").data(true);
        }
        return ResponseEntity.ok().msg("今日未签到").data(false);
    }
}
