package com.wn.mapper;

import com.wn.entity.User;
import com.wn.utils.ResponseEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByEmail(@Param("email") String email);

    User findById(@Param("id") Long id);

    int insert(User user);

    int update(User user);

    int updatePassword(User user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int addPoints(@Param("id") Long id, @Param("points") Integer points);

    int deductPoints(@Param("id") Long id, @Param("points") Integer points);

    List<User> findAll();

    // 添加更新喜爱球队的方法
    int updateFavoriteTeam(@Param("id") Long id, @Param("favoriteTeam") String favoriteTeam);
}
