package com.wn.controller;

import com.wn.service.CheckinService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/checkin")
@CrossOrigin
public class CheckinController {

    @Autowired
    private CheckinService checkinService;

    @PostMapping("/do")
    public ResponseEntity checkin(@RequestBody(required = false) Map<String, Long> body, HttpServletRequest request) {
        Long userId = RequestAuth.userId(request);
        if (userId == null) return ResponseEntity.error().code(401).msg("请先登录");
        return checkinService.checkin(userId);
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity getCheckinStatus(@PathVariable Long userId, HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        return currentUserId == null ? ResponseEntity.error().code(401).msg("请先登录")
                : checkinService.getCheckinStatus(currentUserId);
    }
}
