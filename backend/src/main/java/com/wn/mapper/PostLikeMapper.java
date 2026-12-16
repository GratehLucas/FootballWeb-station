package com.wn.mapper;

import com.wn.entity.PostLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostLikeMapper {

    PostLike findByPostAndUser(@Param("postId") Long postId, @Param("userId") Long userId);

    int insert(PostLike postLike);

    int delete(@Param("postId") Long postId, @Param("userId") Long userId);
}
