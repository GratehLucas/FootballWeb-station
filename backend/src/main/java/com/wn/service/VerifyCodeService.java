package com.wn.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VerifyCodeService {

    @Autowired
    private JavaMailSender mailSender;

    // 内存存储验证码（简单够用）
    private Map<String, CodeInfo> codeCache = new ConcurrentHashMap<>();

    private static class CodeInfo {
        String code;
        long expireTime; // 毫秒时间戳
    }

    /**
     * 发送验证码
     */
    public String sendCode(String email) {
        // 生成6位随机码
        String code = String.format("%06d", new Random().nextInt(999999));

        // 存储，5分钟过期
        CodeInfo info = new CodeInfo();
        info.code = code;
        info.expireTime = System.currentTimeMillis() + 5 * 60 * 1000;
        codeCache.put(email, info);

        // 发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("2656348127@qq.com");
            message.setTo(email);
            message.setSubject("足球平台注册验证码");
            message.setText("您的验证码是：" + code + "，5分钟内有效。");
            mailSender.send(message);
            return code; // 返回验证码方便测试，正式环境可以只返回null
        } catch (Exception e) {
            codeCache.remove(email);
            throw new RuntimeException("邮件发送失败");
        }
    }

    /**
     * 验证验证码
     */
    public boolean verifyCode(String email, String code) {
        CodeInfo info = codeCache.get(email);
        if (info == null) return false;
        if (System.currentTimeMillis() > info.expireTime) {
            codeCache.remove(email);
            return false;
        }
        return info.code.equals(code);
    }
}
