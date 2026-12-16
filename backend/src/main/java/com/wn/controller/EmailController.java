package com.wn.controller;

import com.wn.service.VerifyCodeService;
import com.wn.utils.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/email")
@CrossOrigin
public class EmailController {

    @Autowired
    private VerifyCodeService verifyCodeService;

    @PostMapping("/sendCode")
    public ResponseEntity sendCode(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.error().msg("邮箱不能为空");
        }
        try {
            verifyCodeService.sendCode(email);
            return ResponseEntity.ok().msg("验证码已发送");
        } catch (Exception e) {
            return ResponseEntity.error().msg("发送失败：" + e.getMessage());
        }
    }
}
