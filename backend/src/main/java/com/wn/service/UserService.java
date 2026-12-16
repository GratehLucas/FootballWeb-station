package com.wn.service;

import com.wn.entity.User;
import com.wn.utils.ResponseEntity;

import java.util.List;

public interface UserService {

    /**
     * 用户注册
     */
    ResponseEntity register(User user);

    /**
     * 用户登录
     */
    ResponseEntity login(User user);

    /**
     * 根据ID查询用户
     */
    User getUserById(Long id);

    /**
     * 根据邮箱查询用户
     */
    User getUserByEmail(String email);

    /**
     * 更新用户信息
     */
    ResponseEntity updateUser(User user);

    /**
     * 密码重置
     */
    ResponseEntity resetPassword(Long id, String oldPassword, String newPassword);

    /**
     * 查询用户列表
     */
    ResponseEntity getUserList(Integer pageNum, Integer pageSize);

    /**
     * 修改用户状态
     */
    ResponseEntity updateUserStatus(Long id, Integer status);

    /**
     * 添加积分
     */
    ResponseEntity addPoints(Long userId, Integer points);

    // 添加方法
    ResponseEntity updateFavoriteTeam(Long userId, String favoriteTeam);
}
