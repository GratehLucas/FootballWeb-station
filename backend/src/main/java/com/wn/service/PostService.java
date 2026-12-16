package com.wn.service;

import com.wn.entity.Post;
import com.wn.utils.ResponseEntity;

public interface PostService {

    ResponseEntity createPost(Post post);

    ResponseEntity getPostById(Long id);

    ResponseEntity getPostList(Integer pageNum, Integer pageSize, Long categoryId);

    ResponseEntity updatePost(Post post, Long userId, boolean admin);

    ResponseEntity deletePost(Long id, Long userId, boolean admin);

    ResponseEntity likePost(Long postId, Long userId);

    ResponseEntity collectPost(Long postId, Long userId);

    ResponseEntity searchPosts(String keyword, Integer pageNum, Integer pageSize);

    ResponseEntity getHotPosts(Integer limit);
    ResponseEntity getMyPosts(Long userId, Integer pageNum, Integer pageSize);
}
