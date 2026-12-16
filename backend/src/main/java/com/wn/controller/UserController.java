package com.wn.controller;

import com.wn.dto.RegisterDTO;
import com.wn.entity.User;
import com.wn.mapper.UserMapper;
import com.wn.service.UserService;
import com.wn.service.VerifyCodeService;
import com.wn.utils.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import com.wn.utils.RequestAuth;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
@RequiredArgsConstructor
public class UserController {

//    private final UserService userService;

    @Autowired
    private UserService userService;

    @Autowired
    private VerifyCodeService verifyCodeService;

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity register(@RequestBody RegisterDTO registerDTO) {
        // 1. 验证验证码
        if (!verifyCodeService.verifyCode(registerDTO.getEmail(), registerDTO.getVerifyCode())) {
            return ResponseEntity.error().msg("验证码错误或已过期");
        }

        // 2. 创建User对象
        User user = new User();
        user.setEmail(registerDTO.getEmail());
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());

        return userService.register(user);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity login(@RequestBody User user) {
        return userService.login(user);
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/info/{id}")
    public ResponseEntity getUserInfo(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public ResponseEntity updateUser(@RequestBody User user, HttpServletRequest request) {
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!RequestAuth.isAdmin(request) && !currentUserId.equals(user.getId())) {
            return ResponseEntity.error().code(403).msg("只能修改自己的资料");
        }
        return userService.updateUser(user);
    }

    /**
     * 密码重置
     */
    @PutMapping("/resetPassword")
    public ResponseEntity resetPassword(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long id = ((Number) params.get("id")).longValue();
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!currentUserId.equals(id)) return ResponseEntity.error().code(403).msg("只能修改自己的密码");
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");
        return userService.resetPassword(id, oldPassword, newPassword);
    }

    /**
     * 查询用户列表
     */
    @GetMapping("/list")
    public ResponseEntity getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return userService.getUserList(pageNum, pageSize);
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/status/{id}")
    public ResponseEntity updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        return userService.updateUserStatus(id, status);
    }

    /**
     * 添加积分
     */
    @PutMapping("/points/{id}")
    public ResponseEntity addPoints(@PathVariable Long id, @RequestParam Integer points) {
        return userService.addPoints(id, points);
    }

    @PutMapping("/favoriteTeam")
    public ResponseEntity updateFavoriteTeam(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = null;
        if (params.get("userId") instanceof Integer) {
            userId = ((Integer) params.get("userId")).longValue();
        } else if (params.get("userId") instanceof String) {
            userId = Long.parseLong((String) params.get("userId"));
        }
        String favoriteTeam = (String) params.get("favoriteTeam");
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!currentUserId.equals(userId)) return ResponseEntity.error().code(403).msg("只能修改自己的喜爱球队");
        return userService.updateFavoriteTeam(userId, favoriteTeam);
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar/upload")
    public ResponseEntity uploadAvatar(@RequestParam("file") MultipartFile file,
                                       @RequestParam("userId") Long userId,
                                       HttpServletRequest request) throws IOException {
        Long currentUserId = RequestAuth.userId(request);
        if (currentUserId == null) return ResponseEntity.error().code(401).msg("请先登录");
        if (!currentUserId.equals(userId)) return ResponseEntity.error().code(403).msg("只能修改自己的头像");
        if (file.isEmpty()) {
            return ResponseEntity.error().msg("文件不能为空");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            return ResponseEntity.error().msg("只支持图片格式：jpg、jpeg、png、gif、webp");
        }

        // 检查文件大小（2MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.error().msg("文件大小不能超过2MB");
        }

        // 生成文件名：userId_时间戳.扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = userId + "_" + System.currentTimeMillis() + extension;

        // 使用项目根目录的绝对路径
        String projectPath = System.getProperty("user.dir");
        String uploadPath = projectPath + "/uploads/avatars/";
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File destFile = new File(uploadPath + fileName);
        file.transferTo(destFile);

        // 返回访问URL（相对路径）
        String avatarUrl = "/uploads/avatars/" + fileName;

        // 更新数据库
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setAvatar(avatarUrl);
            userMapper.update(user);
        }

        return ResponseEntity.ok().data(avatarUrl).msg("上传成功");
    }

    /**
     * 获取头像（根据用户ID）
     */
    @GetMapping("/avatar/{userId}")
    public ResponseEntity getAvatar(@PathVariable Long userId) {
        User user = userMapper.findById(userId);
        if (user == null || user.getAvatar() == null) {
            return ResponseEntity.ok().data(null);
        }
        return ResponseEntity.ok().data(user.getAvatar());
    }
}
