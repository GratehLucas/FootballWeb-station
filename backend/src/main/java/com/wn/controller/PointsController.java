package com.wn.controller;

import com.wn.service.PointsService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/points")
@CrossOrigin
public class PointsController {

    @Autowired
    private PointsService pointsService;

    @GetMapping("/{userId}")
    public ResponseEntity getUserPoints(@PathVariable Long userId, HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!currentUserId.equals(userId) && !RequestAuth.isAdmin(request))
            return ResponseEntity.error().code(403).msg("无权查看其他用户积分");
        return pointsService.getUserPoints(userId);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity getPointsHistory(@PathVariable Long userId, HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!currentUserId.equals(userId) && !RequestAuth.isAdmin(request))
            return ResponseEntity.error().code(403).msg("无权查看其他用户积分记录");
        return pointsService.getPointsHistory(userId);
    }
}
