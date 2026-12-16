package com.wn.service.impl;

import com.wn.entity.User;
import com.wn.mapper.UserMapper;
import com.wn.service.PointsService;
import com.wn.service.UserService;
import com.wn.utils.JWTUtil;
import com.wn.utils.MD5Util;
import com.wn.utils.ResponseEntity;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public ResponseEntity register(User user) {
        // 1. 检查邮箱是否已存在
        User existUser = userMapper.findByEmail(user.getEmail());
        if (existUser != null) {
            return ResponseEntity.error().msg("邮箱已被注册");
        }

        // 2. 密码MD5加密
        user.setPassword(MD5Util.encrypt(user.getPassword()));

        // 3. 设置默认值
        user.setRole("user");
        user.setStatus(1);
        user.setPoints(0);

        // 4. 保存用户
        int result = userMapper.insert(user);
        if (result > 0) {
            return ResponseEntity.ok().msg("注册成功");
        }
        return ResponseEntity.error().msg("注册失败");
    }

    @Override
    public ResponseEntity login(User user) {
        // 1. 查询用户
        User loginUser = userMapper.findByEmail(user.getEmail());

        // 2. 验证用户是否存在
        if (loginUser == null) {
            return ResponseEntity.error().msg("用户不存在");
        }

        // 3. 验证密码（MD5加密验证）
        if (!MD5Util.verify(user.getPassword(), loginUser.getPassword())) {
            return ResponseEntity.error().msg("密码错误");
        }

        // 4. 验证账号状态
        if (loginUser.getStatus() != 1) {
            return ResponseEntity.error().msg("账号已被禁用");
        }

        // 5. 生成token
        String token = JWTUtil.generateToken(loginUser);

        // 6. 返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("id", loginUser.getId());
        data.put("email", loginUser.getEmail());
        data.put("username", loginUser.getUsername());
        data.put("role", loginUser.getRole());
        data.put("points", loginUser.getPoints());
        data.put("avatar", loginUser.getAvatar());
        data.put("favoriteTeam", loginUser.getFavoriteTeam());

        return ResponseEntity.ok(data);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public User getUserByEmail(String email) {
        return userMapper.findByEmail(email);
    }

    @Override
    public ResponseEntity updateUser(User user) {
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        int result = userMapper.update(user);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }

    @Override
    public ResponseEntity resetPassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.findById(id);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        if (!MD5Util.verify(oldPassword, user.getPassword())) {
            return ResponseEntity.error().msg("原密码错误");
        }
        user.setPassword(MD5Util.encrypt(newPassword));
        int result = userMapper.updatePassword(user);
        if (result > 0) {
            return ResponseEntity.ok().msg("密码修改成功");
        }
        return ResponseEntity.error().msg("密码修改失败");
    }

    @Override
    public ResponseEntity getUserList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> users = userMapper.findAll();
        PageInfo<User> pageInfo = new PageInfo<>(users);
        Map<String, Object> result = new HashMap<>();
        result.put("list", users);
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity updateUserStatus(Long id, Integer status) {
        int result = userMapper.updateStatus(id, status);
        if (result > 0) {
            return ResponseEntity.ok().msg("状态更新成功");
        }
        return ResponseEntity.error().msg("状态更新失败");
    }

    @Override
    public ResponseEntity addPoints(Long userId, Integer points) {
        return pointsService.addPoints(userId, points, "MANUAL", "管理员添加积分");
    }

    @Override
    public ResponseEntity updateFavoriteTeam(Long userId, String favoriteTeam) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return ResponseEntity.error().msg("用户不存在");
        }
        int result = userMapper.updateFavoriteTeam(userId, favoriteTeam);
        if (result > 0) {
            return ResponseEntity.ok().msg("更新成功");
        }
        return ResponseEntity.error().msg("更新失败");
    }
}
