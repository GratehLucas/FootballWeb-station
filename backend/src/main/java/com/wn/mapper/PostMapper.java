package com.wn.mapper;

import com.wn.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PostMapper {

    Post findById(@Param("id") Long id);

    List<Post> findAll();

    List<Post> findByCategory(@Param("categoryId") Long categoryId);

    List<Post> search(@Param("keyword") String keyword);

    int insert(Post post);

    int update(Post post);

    int softDeleteById(@Param("id") Long id);

    int incrementViewCount(@Param("id") Long id);

    int incrementLikeCount(@Param("id") Long id);

    List<Post> findHotPosts(@Param("limit") Integer limit);

    List<Post> findByUserId(@Param("userId") Long userId);

    int decrementLikeCount(@Param("id") Long id);
}
